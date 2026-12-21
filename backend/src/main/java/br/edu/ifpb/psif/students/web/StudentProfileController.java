package br.edu.ifpb.psif.students.web;

import java.util.UUID;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import br.edu.ifpb.psif.auth.application.SessionAuthentication;
import br.edu.ifpb.psif.printing.application.DocumentPrintService;
import br.edu.ifpb.psif.printing.domain.PrintedDocumentType;
import br.edu.ifpb.psif.students.application.StudentProfileService;
import br.edu.ifpb.psif.students.application.StudentVisibilityService;
import br.edu.ifpb.psif.users.domain.User;

/**
 * Endpoints REST do perfil do aluno (T08).
 */
@RestController
@Tag(name = "Perfil do aluno", description = "Perfil do aluno e impressão da ficha (T08)")
public class StudentProfileController {

    private static final String PROBLEM_JSON = MediaType.APPLICATION_PROBLEM_JSON_VALUE;
    private static final String JSON = MediaType.APPLICATION_JSON_VALUE;

    private final StudentProfileService profiles;
    private final StudentVisibilityService visibility;
    private final DocumentPrintService prints;

    /**
     * Cria o controlador do perfil do aluno.
     *
     * @param profiles perfis de alunos
     * @param visibility política de visibilidade de alunos
     * @param prints registro de impressões
     */
    public StudentProfileController(
            StudentProfileService profiles, StudentVisibilityService visibility, DocumentPrintService prints) {
        this.profiles = profiles;
        this.visibility = visibility;
        this.prints = prints;
    }

    /**
     * Abre o perfil de um aluno, com os dados que o perfil da sessão pode ver.
     */
    @GetMapping(value = "/students/{id}/profile", produces = JSON)
    @PreAuthorize("hasAuthority('STUDENTS_VIEW')")
    @Operation(operationId = "getStudentProfile", summary = "Consultar o perfil de um aluno")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Perfil no formato de quem abre"),
        @ApiResponse(responseCode = "401", description = "Autenticação necessária",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "404", description = "Aluno inexistente ou fora da visibilidade",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<StudentProfileResponse> getStudentProfile(
            @Parameter(hidden = true) @AuthenticationPrincipal SessionAuthentication authentication,
            @PathVariable UUID id) {
        User user = authentication.user();

        return ResponseEntity.ok(StudentProfileResponseMapper.toResponse(profiles.open(user, id), user.getRole()));
    }

    /**
     * Abre o perfil do próprio aluno.
     */
    @GetMapping(value = "/me/student-profile", produces = JSON)
    @PreAuthorize("hasAuthority('STUDENTS_VIEW')")
    @Operation(operationId = "getMyStudentProfile", summary = "Consultar o perfil do próprio aluno")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Perfil do aluno da sessão"),
        @ApiResponse(responseCode = "401", description = "Autenticação necessária",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "403", description = "Perfil diferente de aluno",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<StudentProfileResponse> getMyStudentProfile(
            @Parameter(hidden = true) @AuthenticationPrincipal SessionAuthentication authentication) {
        User user = authentication.user();

        return ResponseEntity.ok(StudentProfileResponseMapper.toResponse(profiles.openOwn(user), user.getRole()));
    }

    /**
     * Registra a impressão da ficha de um aluno, antes de ela ser impressa.
     */
    @PostMapping(value = "/students/{id}/record-prints", produces = JSON)
    @PreAuthorize("hasAuthority('STUDENTS_PRINT_RECORD')")
    @Operation(operationId = "registerStudentRecordPrint", summary = "Registrar a impressão da ficha de um aluno")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Impressão registrada"),
        @ApiResponse(responseCode = "401", description = "Autenticação necessária",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "403", description = "Permissão negada",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "404", description = "Aluno inexistente ou fora da visibilidade",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<StudentRecordPrintResponse> registerStudentRecordPrint(
            @Parameter(hidden = true) @AuthenticationPrincipal SessionAuthentication authentication,
            @PathVariable UUID id) {
        User user = authentication.user();
        visibility.open(user, id);

        return ResponseEntity.status(HttpStatus.CREATED).body(new StudentRecordPrintResponse(
                prints.register(PrintedDocumentType.STUDENT_RECORD, id, user.getId())));
    }
}
