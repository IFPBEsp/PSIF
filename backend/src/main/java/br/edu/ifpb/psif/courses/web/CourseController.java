package br.edu.ifpb.psif.courses.web;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.edu.ifpb.psif.shared.error.ResourceNotFoundException;
import br.edu.ifpb.psif.shared.pagination.PageResponse;

/**
 * Endpoint provisório de cursos, com a estrutura final e respostas fixas.
 * <p>
 * Existe só no perfil {@code dev}, para o frontend gerar o client a partir do OpenAPI antes das
 * regras da T20. Os parâmetros da listagem e os dados enviados são ignorados, exceto o que o
 * cadastro e a edição devolvem de volta. Quando as regras entrarem, o controller perde o perfil e
 * passa a chamar os serviços, mantendo rotas, DTOs e status.
 */
@RestController
@Profile("dev")
@RequestMapping("/courses")
@Tag(name = "Cursos", description = "Cadastro de cursos (T20)")
public class CourseController {

    private static final String PROBLEM_JSON = MediaType.APPLICATION_PROBLEM_JSON_VALUE;
    private static final String JSON = MediaType.APPLICATION_JSON_VALUE;
    private static final String COURSE_NOT_FOUND = "Curso não encontrado.";

    private static final AuditActorResponse ACTOR = new AuditActorResponse(
            UUID.fromString("10000000-0000-0000-0000-000000000001"), "Ana Paula Ferreira");
    private static final Instant CREATED_AT = Instant.parse("2026-11-20T12:00:00Z");
    private static final Instant UPDATED_AT = Instant.parse("2026-12-03T12:00:00Z");

    private static final CourseResponse TIN = new CourseResponse(
            UUID.fromString("20000000-0000-0000-0000-000000000001"), "TIN", "Técnico em Informática", 4,
            "ACTIVE", CREATED_AT, ACTOR, UPDATED_AT, ACTOR);
    private static final CourseResponse TAD = new CourseResponse(
            UUID.fromString("20000000-0000-0000-0000-000000000002"), "TAD", "Técnico em Administração", 3,
            "ACTIVE", CREATED_AT, ACTOR, null, null);
    private static final UUID NEW_COURSE_ID = UUID.fromString("20000000-0000-0000-0000-000000000099");

    /**
     * Lista cursos com paginação, busca e filtro de situação.
     *
     * @param q busca por sigla ou nome
     * @param status filtro de situação
     * @param page número da página
     * @param size itens por página
     * @param sort ordenação
     * @return página fixa com os cursos de exemplo
     */
    @GetMapping(produces = JSON)
    @Operation(operationId = "listCourses", summary = "Listar cursos")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Página de cursos"),
        @ApiResponse(responseCode = "400", description = "Parâmetro de listagem inválido",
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

        return ResponseEntity.ok(new PageResponse<>(List.of(TIN, TAD), 0, 20, 2, 1));
    }

    /**
     * Consulta um curso pelo identificador.
     *
     * @param id identificador do curso
     * @return o curso de exemplo correspondente
     */
    @GetMapping(value = "/{id}", produces = JSON)
    @Operation(operationId = "getCourse", summary = "Consultar um curso")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Curso encontrado"),
        @ApiResponse(responseCode = "404", description = "Curso não encontrado",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<CourseResponse> getCourse(@PathVariable UUID id) {
        return ResponseEntity.ok(find(id));
    }

    /**
     * Cadastra um curso como Ativo.
     *
     * @param request dados do curso
     * @return o curso criado, com o endereço dele no cabeçalho {@code Location}
     */
    @PostMapping(consumes = JSON, produces = JSON)
    @Operation(operationId = "createCourse", summary = "Cadastrar um curso")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Curso cadastrado como Ativo"),
        @ApiResponse(responseCode = "400", description = "Campo inválido, com o campo em fields",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "409", description = "Sigla ou nome já usados, com o campo em fields",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<CourseResponse> createCourse(@RequestBody CourseRequest request) {
        CourseResponse created = new CourseResponse(NEW_COURSE_ID, request.code(), request.name(),
                valueOrDefault(request.seriesCount(), 1), "ACTIVE", UPDATED_AT, ACTOR, null, null);

        return ResponseEntity.created(URI.create("/courses/" + NEW_COURSE_ID)).body(created);
    }

    /**
     * Edita sigla, nome e número de séries de um curso, sem mudar a situação.
     *
     * @param id identificador do curso
     * @param request dados do curso
     * @return o curso com os dados enviados
     */
    @PutMapping(value = "/{id}", consumes = JSON, produces = JSON)
    @Operation(operationId = "updateCourse", summary = "Editar um curso")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Curso atualizado"),
        @ApiResponse(responseCode = "400", description = "Campo inválido, com o campo em fields",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "404", description = "Curso não encontrado",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "409", description = "Sigla ou nome já usados, com o campo em fields",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "422", description = "Número de séries menor que a maior série de turma ativa",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<CourseResponse> updateCourse(
            @PathVariable UUID id, @RequestBody CourseRequest request) {

        CourseResponse current = find(id);
        CourseResponse updated = new CourseResponse(current.id(), request.code(), request.name(),
                valueOrDefault(request.seriesCount(), current.seriesCount()), current.status(),
                current.createdAt(), current.createdBy(), UPDATED_AT, ACTOR);

        return ResponseEntity.ok(updated);
    }

    /**
     * Inativa um curso.
     *
     * @param id identificador do curso
     * @return o curso Inativo
     */
    @PostMapping(value = "/{id}/inactivate", produces = JSON)
    @Operation(operationId = "inactivateCourse", summary = "Inativar um curso")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Curso inativado"),
        @ApiResponse(responseCode = "404", description = "Curso não encontrado",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "422", description = "Curso com turmas ativas",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<CourseResponse> inactivateCourse(@PathVariable UUID id) {
        return ResponseEntity.ok(withStatus(find(id), "INACTIVE"));
    }

    /**
     * Reativa um curso.
     *
     * @param id identificador do curso
     * @return o curso Ativo
     */
    @PostMapping(value = "/{id}/reactivate", produces = JSON)
    @Operation(operationId = "reactivateCourse", summary = "Reativar um curso")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Curso reativado"),
        @ApiResponse(responseCode = "404", description = "Curso não encontrado",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<CourseResponse> reactivateCourse(@PathVariable UUID id) {
        return ResponseEntity.ok(withStatus(find(id), "ACTIVE"));
    }

    private static CourseResponse find(UUID id) {
        return List.of(TIN, TAD).stream()
                .filter(course -> course.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(COURSE_NOT_FOUND));
    }

    private static CourseResponse withStatus(CourseResponse course, String status) {
        return new CourseResponse(course.id(), course.code(), course.name(), course.seriesCount(), status,
                course.createdAt(), course.createdBy(), UPDATED_AT, ACTOR);
    }

    private static int valueOrDefault(Integer value, int fallback) {
        return value == null ? fallback : value;
    }
}
