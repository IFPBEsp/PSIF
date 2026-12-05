package br.edu.ifpb.psif.students.application;

import java.util.UUID;

import org.springframework.stereotype.Service;

import br.edu.ifpb.psif.shared.error.ResourceNotFoundException;
import br.edu.ifpb.psif.students.domain.StudentPage;
import br.edu.ifpb.psif.students.domain.StudentScope;
import br.edu.ifpb.psif.students.domain.StudentSummary;
import br.edu.ifpb.psif.students.infrastructure.StudentVisibilityRepository;
import br.edu.ifpb.psif.users.domain.User;

/**
 * Aplica a política de visibilidade de alunos ao perfil da sessão.
 * <p>
 * A listagem e a abertura do aluno usam o mesmo escopo. Um aluno inexistente e um aluno fora do
 * escopo produzem a mesma resposta, sem revelar que o registro existe.
 */
@Service
public class StudentVisibilityService {

    private static final String NOT_FOUND_DETAIL = "Aluno não encontrado.";

    private static final int MAX_PAGE_SIZE = 100;

    private final StudentVisibilityRepository repository;

    /**
     * Cria o serviço de visibilidade de alunos.
     *
     * @param repository consulta de alunos no escopo
     */
    public StudentVisibilityService(StudentVisibilityRepository repository) {
        this.repository = repository;
    }

    /**
     * Resolve o escopo de visibilidade do perfil.
     *
     * @param user conta da sessão, pode ser nula
     * @return o escopo do perfil, ou {@code NONE} quando não é possível resolver
     */
    public StudentScope scopeFor(User user) {
        if (user == null || user.getRole() == null) {
            return StudentScope.NONE;
        }

        return switch (user.getRole()) {
            case PSYCHOPEDAGOGUE -> StudentScope.ALL;
            case TEACHER -> StudentScope.TEACHER;
            case STUDENT -> StudentScope.STUDENT;
            case GUARDIAN -> StudentScope.GUARDIAN;
        };
    }

    /**
     * Indica se o aluno está no escopo do usuário.
     *
     * @param user conta da sessão
     * @param studentId aluno consultado
     * @return verdadeiro quando o aluno existe e está no escopo
     */
    public boolean canView(User user, UUID studentId) {
        return repository.canView(user.getId(), scopeFor(user), studentId);
    }

    /**
     * Lista uma página de alunos no escopo do usuário.
     *
     * @param user conta da sessão
     * @param page número da página, a partir de zero
     * @param size tamanho da página
     * @return a página com o total de alunos no escopo
     */
    public StudentPage list(User user, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);

        return repository.findPage(user.getId(), scopeFor(user), safePage, safeSize);
    }

    /**
     * Abre um aluno do escopo do usuário.
     *
     * @param user conta da sessão
     * @param studentId aluno consultado
     * @return o aluno, quando existe e está no escopo
     * @throws ResourceNotFoundException quando o aluno não existe ou está fora do escopo
     */
    public StudentSummary open(User user, UUID studentId) {
        return repository.findVisible(user.getId(), scopeFor(user), studentId)
                .orElseThrow(() -> new ResourceNotFoundException(NOT_FOUND_DETAIL));
    }
}
