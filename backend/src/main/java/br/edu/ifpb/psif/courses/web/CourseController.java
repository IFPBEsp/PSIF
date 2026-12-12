package br.edu.ifpb.psif.courses.web;

import java.net.URI;
import java.util.UUID;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.edu.ifpb.psif.auth.application.SessionAuthentication;
import br.edu.ifpb.psif.courses.application.CourseCommandService;
import br.edu.ifpb.psif.courses.application.CourseQueryService;
import br.edu.ifpb.psif.shared.pagination.PageResponse;

/**
 * Endpoints REST do cadastro de cursos (T20).
 */
@RestController
@RequestMapping("/courses")
@Tag(name = "Cursos", description = "Cadastro de cursos (T20)")
public class CourseController {

    private static final String PROBLEM_JSON = MediaType.APPLICATION_PROBLEM_JSON_VALUE;
    private static final String JSON = MediaType.APPLICATION_JSON_VALUE;

    private final CourseQueryService queryService;
    private final CourseCommandService commandService;

    public CourseController(
            CourseQueryService queryService,
            CourseCommandService commandService) {
        this.queryService = queryService;
        this.commandService = commandService;
    }

    /**
     * Lista cursos com paginação, busca e filtro de situação.
     */
    @GetMapping(produces = JSON)
    @PreAuthorize("hasAuthority('COURSES_VIEW')")
    @Operation(operationId = "listCourses", summary = "Listar cursos")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Página de cursos"),
        @ApiResponse(responseCode = "400", description = "Parâmetro de listagem inválido",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "401", description = "Autenticação necessária",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "403", description = "Permissão negada",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<PageResponse<CourseResponse>> listCourses(
            @Parameter(description = "Busca por sigla ou nome, a partir de 2 caracteres, sem diferenciar "
                    + "maiúsculas, minúsculas e acentos") @RequestParam(required = false) String q,
            @Parameter(description = "Filtro de situação",
                    schema = @Schema(allowableValues = {"ATIVOS", "INATIVOS", "TODOS"}, defaultValue = "ATIVOS"))
            @RequestParam(defaultValue = "ATIVOS") String status,
            @Parameter(description = "Número da página, a partir de 0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Itens por página, de 1 a 100") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Ordenação no formato campo,direção; só code,asc é aceito",
                    schema = @Schema(allowableValues = {"code,asc"}, defaultValue = "code,asc"))
            @RequestParam(defaultValue = "code,asc") String sort) {

        return ResponseEntity.ok(PageResponse.from(
                queryService.list(q, status, page, size, sort).map(CourseResponseMapper::toResponse)));
    }

    /**
     * Consulta um curso pelo identificador.
     */
    @GetMapping(value = "/{id}", produces = JSON)
    @PreAuthorize("hasAuthority('COURSES_VIEW')")
    @Operation(operationId = "getCourse", summary = "Consultar um curso")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Curso encontrado"),
        @ApiResponse(responseCode = "401", description = "Autenticação necessária",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "403", description = "Permissão negada",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "404", description = "Curso não encontrado",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<CourseResponse> getCourse(@PathVariable UUID id) {
        return ResponseEntity.ok(CourseResponseMapper.toResponse(queryService.getById(id)));
    }

    /**
     * Cadastra um curso como Ativo.
     */
    @PostMapping(consumes = JSON, produces = JSON)
    @PreAuthorize("hasAuthority('COURSES_CREATE')")
    @Operation(operationId = "createCourse", summary = "Cadastrar um curso")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Curso cadastrado como Ativo"),
        @ApiResponse(responseCode = "400", description = "Campo inválido, com o campo em fields",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "401", description = "Autenticação necessária",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "403", description = "Permissão negada",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "409", description = "Sigla ou nome já usados, com o campo em fields",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<CourseResponse> createCourse(
            @Parameter(hidden = true) @AuthenticationPrincipal SessionAuthentication authentication,
            @Valid @RequestBody CourseRequest request) {
        CourseResponse created = CourseResponseMapper.toResponse(
                commandService.create(request.toCommand(), authentication.user().getId()));
        return ResponseEntity.created(URI.create("/courses/" + created.id())).body(created);
    }

    /**
     * Edita sigla, nome e número de séries de um curso, sem mudar a situação.
     */
    @PutMapping(value = "/{id}", consumes = JSON, produces = JSON)
    @PreAuthorize("hasAuthority('COURSES_UPDATE')")
    @Operation(operationId = "updateCourse", summary = "Editar um curso")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Curso atualizado"),
        @ApiResponse(responseCode = "400", description = "Campo inválido, com o campo em fields",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "401", description = "Autenticação necessária",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "403", description = "Permissão negada",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "404", description = "Curso não encontrado",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "409", description = "Sigla ou nome já usados, com o campo em fields",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "422", description = "Número de séries menor que a maior série de turma ativa",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<CourseResponse> updateCourse(
            @Parameter(hidden = true) @AuthenticationPrincipal SessionAuthentication authentication,
            @PathVariable UUID id,
            @Valid @RequestBody CourseRequest request) {
        return ResponseEntity.ok(CourseResponseMapper.toResponse(
                commandService.update(id, request.toCommand(), authentication.user().getId())));
    }

    /**
     * Inativa um curso.
     */
    @PostMapping(value = "/{id}/inactivate", produces = JSON)
    @PreAuthorize("hasAuthority('COURSES_CHANGE_STATUS')")
    @Operation(operationId = "inactivateCourse", summary = "Inativar um curso")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Curso inativado"),
        @ApiResponse(responseCode = "401", description = "Autenticação necessária",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "403", description = "Permissão negada",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "404", description = "Curso não encontrado",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "422", description = "Curso com turmas ativas",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<CourseResponse> inactivateCourse(
            @Parameter(hidden = true) @AuthenticationPrincipal SessionAuthentication authentication,
            @PathVariable UUID id) {
        return ResponseEntity.ok(CourseResponseMapper.toResponse(
                commandService.inactivate(id, authentication.user().getId())));
    }

    /**
     * Reativa um curso.
     */
    @PostMapping(value = "/{id}/reactivate", produces = JSON)
    @PreAuthorize("hasAuthority('COURSES_CHANGE_STATUS')")
    @Operation(operationId = "reactivateCourse", summary = "Reativar um curso")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Curso reativado"),
        @ApiResponse(responseCode = "401", description = "Autenticação necessária",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "403", description = "Permissão negada",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "404", description = "Curso não encontrado",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<CourseResponse> reactivateCourse(
            @Parameter(hidden = true) @AuthenticationPrincipal SessionAuthentication authentication,
            @PathVariable UUID id) {
        return ResponseEntity.ok(CourseResponseMapper.toResponse(
                commandService.reactivate(id, authentication.user().getId())));
    }
}
