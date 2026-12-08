package br.edu.ifpb.testsupport;

import java.util.UUID;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.edu.ifpb.psif.auth.application.SessionAuthentication;
import br.edu.ifpb.psif.students.application.StudentVisibilityService;
import br.edu.ifpb.psif.students.domain.StudentPage;
import br.edu.ifpb.psif.students.domain.StudentSummary;

/**
 * Endpoints usados apenas nos testes de integração para exercitar a política de visibilidade de
 * alunos, que ainda não possui telas próprias.
 */
@RestController
public class StudentVisibilityTestController {

    private final StudentVisibilityService visibility;

    /**
     * Cria o controlador de prova.
     *
     * @param visibility política de visibilidade de alunos
     */
    public StudentVisibilityTestController(StudentVisibilityService visibility) {
        this.visibility = visibility;
    }

    /**
     * Lista alunos no escopo da sessão.
     *
     * @param authentication sessão autenticada
     * @param page número da página
     * @param size tamanho da página
     * @return a página restrita ao escopo
     */
    @GetMapping("/test/students")
    public StudentPage list(
            @AuthenticationPrincipal SessionAuthentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return visibility.list(authentication.user(), page, size);
    }

    /**
     * Abre um aluno no escopo da sessão.
     *
     * @param authentication sessão autenticada
     * @param id aluno consultado
     * @return o aluno, quando está no escopo
     */
    @GetMapping("/test/students/{id}")
    public StudentSummary open(
            @AuthenticationPrincipal SessionAuthentication authentication, @PathVariable UUID id) {

        return visibility.open(authentication.user(), id);
    }
}
