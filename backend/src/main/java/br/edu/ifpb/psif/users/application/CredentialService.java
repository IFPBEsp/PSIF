package br.edu.ifpb.psif.users.application;

import java.util.List;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifpb.psif.auth.application.PasswordPolicy;
import br.edu.ifpb.psif.shared.error.BusinessRuleException;
import br.edu.ifpb.psif.shared.error.ResourceNotFoundException;
import br.edu.ifpb.psif.users.domain.User;
import br.edu.ifpb.psif.users.domain.UserRepository;
import br.edu.ifpb.psif.users.domain.UserStatus;

/**
 * Redefine a senha de uma conta em nome de uma Psicopedagoga autorizada.
 * <p>
 * A operação grava apenas o hash forte, volta a conta para o primeiro acesso pendente e revoga
 * todas as sessões do alvo na mesma transação. A senha em claro existe apenas no retorno para a
 * resposta da operação.
 */
@Service
public class CredentialService {

    private static final String USER_NOT_FOUND = "Usuário não encontrado.";

    private static final String INACTIVE_ACCOUNT = "Reative a conta antes de redefinir a senha.";

    private static final String REQUESTER_NOT_ACTIVE =
            "Sua conta não está mais ativa. Entre de novo para continuar.";

    private static final String SELF_RESET =
            "A troca da própria senha deve ser feita em Minha conta, informando a senha atual.";

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final SessionRevoker sessions;

    /**
     * Cria o serviço de credenciais.
     *
     * @param users acesso às contas
     * @param passwordEncoder codificador do hash forte
     * @param sessions porta de revogação de sessões
     */
    public CredentialService(
            UserRepository users, PasswordEncoder passwordEncoder, SessionRevoker sessions) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.sessions = sessions;
    }

    /**
     * Redefine a senha do alvo e devolve a senha provisória usada.
     * <p>
     * Quando nenhuma senha é informada, gera uma automaticamente. A senha digitada precisa
     * atender à regra `RG-03`.
     *
     * @param requesterId conta da Psicopedagoga autenticada
     * @param targetId conta que terá a senha redefinida
     * @param provisionalPassword senha digitada, nula ou vazia para gerar
     * @return a senha provisória em claro, para ser exibida uma única vez
     * @throws ResourceNotFoundException quando o alvo não existe
     * @throws BusinessRuleException quando o alvo é a própria pessoa ou está inativo, quando quem pede
     *     não está mais Ativo, ou quando a senha digitada não atende à regra de senha
     */
    @Transactional
    public String resetPassword(UUID requesterId, UUID targetId, String provisionalPassword) {
        if (targetId.equals(requesterId)) {
            throw new BusinessRuleException(SELF_RESET);
        }

        // Mesma ordem de trava da inativação da equipe: primeiro as contas Ativas, depois o alvo. Assim a
        // redefinição não desfaz uma inativação nem uma edição feitas ao mesmo tempo, e quem pede precisa
        // continuar Ativo, o que garante que sobra uma pessoa Ativa na equipe (RN-06 da T23).
        List<User> activePsychopedagogues = users.lockActivePsychopedagogues();
        User target = users.findByIdForUpdate(targetId)
                .orElseThrow(() -> new ResourceNotFoundException(USER_NOT_FOUND));

        if (activePsychopedagogues.stream().noneMatch(active -> active.getId().equals(requesterId))) {
            throw new BusinessRuleException(REQUESTER_NOT_ACTIVE);
        }

        if (target.getStatus() == UserStatus.INACTIVE) {
            throw new BusinessRuleException(INACTIVE_ACCOUNT);
        }

        String password = password(provisionalPassword);
        target.resetPassword(passwordEncoder.encode(password));
        sessions.revokeAll(target.getId());

        return password;
    }

    private String password(String provisionalPassword) {
        if (provisionalPassword == null || provisionalPassword.isBlank()) {
            return ProvisionalPasswordGenerator.generate();
        }

        PasswordPolicy.validate(provisionalPassword);

        return provisionalPassword;
    }
}
