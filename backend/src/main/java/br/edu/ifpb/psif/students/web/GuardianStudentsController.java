package br.edu.ifpb.psif.students.web;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.edu.ifpb.psif.auth.application.SessionAuthentication;
import br.edu.ifpb.psif.students.application.StudentVisibilityService;

/**
 * Expõe os alunos do responsável autenticado para a escolha do aluno.
 */
@RestController
@RequestMapping("/me/students")
@Tag(name = "Alunos do responsavel", description = "Alunos vinculados ao responsável autenticado")
public class GuardianStudentsController {

    private final StudentVisibilityService visibility;

    /**
     * Cria o controlador dos alunos do responsável.
     *
     * @param visibility política de visibilidade de alunos
     */
    public GuardianStudentsController(StudentVisibilityService visibility) {
        this.visibility = visibility;
    }

    /**
     * Lista os alunos ativos do responsável com acesso permitido, em ordem de nome.
     *
     * @param authentication sessão autenticada do responsável
     * @return os alunos do responsável
     */
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(operationId = "listMyStudents", summary = "Listar os alunos do responsável autenticado")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Alunos ativos com acesso permitido, ordenados por nome",
                content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                        array = @ArraySchema(schema = @Schema(implementation = GuardianStudentResponse.class)))),
        @ApiResponse(responseCode = "401", description = "Sessão ausente ou inválida",
                content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                        schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "403", description = "Perfil diferente de responsável",
                content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                        schema = @Schema(implementation = ProblemDetail.class)))
    })
    public List<GuardianStudentResponse> list(
            @Parameter(hidden = true) @AuthenticationPrincipal SessionAuthentication authentication) {
        return visibility.listGuardianStudents(authentication.user()).stream()
                .map(student -> new GuardianStudentResponse(student.id(), student.name(), student.className()))
                .toList();
    }
}
