package br.edu.ifpb.psif.staff.application;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import jakarta.persistence.EntityManager;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifpb.psif.auth.application.PasswordPolicy;
import br.edu.ifpb.psif.shared.error.BusinessRuleException;
import br.edu.ifpb.psif.shared.error.ConflictException;
import br.edu.ifpb.psif.shared.error.FieldValidationException;
import br.edu.ifpb.psif.shared.error.ResourceNotFoundException;
import br.edu.ifpb.psif.shared.error.UniqueViolationTranslator;
import br.edu.ifpb.psif.staff.infrastructure.StaffRepository;
import br.edu.ifpb.psif.users.application.SessionRevoker;
import br.edu.ifpb.psif.users.domain.EmailDomainPolicy;
import br.edu.ifpb.psif.users.domain.User;
import br.edu.ifpb.psif.users.domain.UserRepository;
import br.edu.ifpb.psif.users.domain.UserRole;

/**
 * Casos de uso de escrita da equipe: cadastrar, editar, inativar e reativar (T23).
 * <p>
 * Devolve a conta com quem criou e quem editou já carregados; a conversão para a resposta da API fica na
 * camada de entrada.
 */
@Service
@Transactional
public class StaffCommandService {

    /**
     * Resultado do cadastro: a pessoa criada e a senha provisória, que só existe em claro neste retorno.
     *
     * @param member pessoa cadastrada, com os autores carregados
     * @param provisionalPassword senha provisória, para ser exibida uma única vez
     */
    public record CreatedStaffMember(User member, String provisionalPassword) {
    }

    static final String EMAIL_OUTSIDE_DOMAIN_MESSAGE = "Use um e-mail institucional com o domínio @ifpb.edu.br.";
    static final String DUPLICATE_EMAIL_MESSAGE =
            "Já existe uma conta com este e-mail. Use outro e-mail e salve de novo.";
    static final String INVALID_PASSWORD_MESSAGE =
            "A senha deve ter no mínimo 8 caracteres, com letras e números. Corrija e salve de novo.";
    static final String LAST_ACTIVE_MESSAGE = "Esta é a última pessoa ativa com o perfil Psicopedagoga. "
            + "Garanta outra pessoa ativa antes de inativar esta.";
    static final String SELF_INACTIVATION_MESSAGE =
            "Você não pode inativar a própria conta. Peça a outra pessoa da equipe.";

    private static final String EMAIL_FIELD = "email";
    private static final String PASSWORD_FIELD = "password";

    private static final UniqueViolationTranslator UNIQUE_VIOLATIONS = UniqueViolationTranslator.of(Map.of(
            "uk_users_email", new UniqueViolationTranslator.FieldConflict(EMAIL_FIELD, DUPLICATE_EMAIL_MESSAGE)));

    private final StaffRepository staffRepository;
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final SessionRevoker sessions;
    private final EntityManager entityManager;
    private final Clock clock;

    /**
     * Cria o serviço de escrita da equipe.
     *
     * @param staffRepository acesso às contas da equipe
     * @param users acesso às contas, para a trava das contas Ativas compartilhada com a redefinição de senha
     * @param passwordEncoder codificador do hash forte da senha
     * @param sessions porta de revogação de sessões
     * @param entityManager gerenciador de persistência
     * @param clock relógio usado na auditoria
     */
    public StaffCommandService(
            StaffRepository staffRepository,
            UserRepository users,
            PasswordEncoder passwordEncoder,
            SessionRevoker sessions,
            EntityManager entityManager,
            Clock clock) {
        this.staffRepository = staffRepository;
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.sessions = sessions;
        this.entityManager = entityManager;
        this.clock = clock;
    }

    /**
     * Cadastra uma pessoa da equipe com o perfil Psicopedagoga, aguardando o primeiro acesso (RN-03, RN-04).
     *
     * @param command dados da pessoa
     * @param password senha provisória digitada
     * @param actorId quem cadastra
     * @return a pessoa criada e a senha provisória em claro, para exibir uma única vez
     * @throws FieldValidationException quando o e-mail ou a senha não seguem as regras (RN-02, RG-03)
     * @throws ConflictException quando o e-mail já é de outra conta
     */
    public CreatedStaffMember create(SaveStaffMemberCommand command, String password, UUID actorId) {
        String email = validEmail(command.email());
        validatePassword(password);

        if (staffRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException(EMAIL_FIELD, DUPLICATE_EMAIL_MESSAGE);
        }

        User member = User.createStaffMember(
                command.name(), email, passwordEncoder.encode(password), command.jobTitle(), actorId);
        User saved = saveAndFlushTranslatingConflict(member);
        entityManager.detach(saved);

        return new CreatedStaffMember(reload(saved.getId()), password);
    }

    /**
     * Edita nome, cargo e e-mail, sem mudar a situação, a senha nem o perfil.
     *
     * @param id pessoa editada
     * @param command novos dados
     * @param actorId quem edita
     * @return a pessoa atualizada
     * @throws ResourceNotFoundException quando o id não existe ou não é do perfil Psicopedagoga
     * @throws FieldValidationException quando o e-mail não usa o domínio institucional
     * @throws ConflictException quando o e-mail já é de outra conta
     */
    public User update(UUID id, SaveStaffMemberCommand command, UUID actorId) {
        User member = lock(id);
        String email = validEmail(command.email());

        if (staffRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new ConflictException(EMAIL_FIELD, DUPLICATE_EMAIL_MESSAGE);
        }

        member.updateStaffProfile(command.name(), email, command.jobTitle(), actorId, Instant.now(clock));
        saveAndFlushTranslatingConflict(member);
        entityManager.detach(member);

        return reload(id);
    }

    /**
     * Inativa uma pessoa da equipe e encerra as sessões dela (RN-09, RG-05). Repetir não muda nada.
     * <p>
     * Ninguém inativa a si mesmo (RN-07), e sempre sobra uma pessoa Ativa (RN-06). As contas Ativas são
     * travadas na mesma ordem antes da contagem, então duas inativações simultâneas são feitas uma depois da
     * outra, e a segunda vê o resultado da primeira.
     *
     * @param id pessoa inativada
     * @param actorId quem inativa
     * @return a pessoa Inativa
     * @throws ResourceNotFoundException quando o id não existe ou não é do perfil Psicopedagoga
     * @throws BusinessRuleException quando é a própria conta ou a última pessoa Ativa
     */
    public User inactivate(UUID id, UUID actorId) {
        if (id.equals(actorId)) {
            throw new BusinessRuleException(SELF_INACTIVATION_MESSAGE);
        }

        List<User> activeMembers = users.lockActivePsychopedagogues();
        User member = lock(id);

        boolean anotherActiveRemains = activeMembers.stream().anyMatch(active -> !active.getId().equals(id));
        if (!anotherActiveRemains) {
            throw new BusinessRuleException(LAST_ACTIVE_MESSAGE);
        }

        if (member.inactivate(actorId, Instant.now(clock))) {
            staffRepository.saveAndFlush(member);
            sessions.revokeAllForDisabledAccount(id);
        }
        entityManager.detach(member);

        return reload(id);
    }

    /**
     * Reativa uma pessoa da equipe. Repetir não muda nada.
     *
     * @param id pessoa reativada
     * @param actorId quem reativa
     * @return a pessoa Ativa, ou aguardando o primeiro acesso se nunca entrou
     * @throws ResourceNotFoundException quando o id não existe ou não é do perfil Psicopedagoga
     */
    public User reactivate(UUID id, UUID actorId) {
        User member = lock(id);

        if (member.reactivate(actorId, Instant.now(clock))) {
            staffRepository.saveAndFlush(member);
        }
        entityManager.detach(member);

        return reload(id);
    }

    private String validEmail(String email) {
        String normalized = EmailDomainPolicy.normalize(email);
        try {
            EmailDomainPolicy.validate(UserRole.PSYCHOPEDAGOGUE, normalized);
        } catch (BusinessRuleException exception) {
            throw new FieldValidationException(EMAIL_FIELD, EMAIL_OUTSIDE_DOMAIN_MESSAGE);
        }
        return normalized;
    }

    private void validatePassword(String password) {
        if (!PasswordPolicy.isValid(password)) {
            throw new FieldValidationException(PASSWORD_FIELD, INVALID_PASSWORD_MESSAGE);
        }
    }

    private User lock(UUID id) {
        return staffRepository.findStaffMemberForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException(StaffQueryService.STAFF_MEMBER_NOT_FOUND));
    }

    private User saveAndFlushTranslatingConflict(User member) {
        try {
            return staffRepository.saveAndFlush(member);
        } catch (DataIntegrityViolationException exception) {
            throw UNIQUE_VIOLATIONS.translate(exception);
        }
    }

    private User reload(UUID id) {
        return staffRepository.findStaffMember(id)
                .orElseThrow(() -> new ResourceNotFoundException(StaffQueryService.STAFF_MEMBER_NOT_FOUND));
    }
}
