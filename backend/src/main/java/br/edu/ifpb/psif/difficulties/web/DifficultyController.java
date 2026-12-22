package br.edu.ifpb.psif.difficulties.web;

import java.net.URI;
import java.util.List;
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
import br.edu.ifpb.psif.difficulties.application.DifficultyCommandService;
import br.edu.ifpb.psif.difficulties.application.DifficultyQueryService;
import br.edu.ifpb.psif.shared.pagination.PageResponse;

/**
 * Endpoints REST do catálogo de dificuldades (T22).
 */
@RestController
@RequestMapping("/difficulties")
@Tag(name = "Dificuldades", description = "Catálogo de dificuldades (T22)")
public class DifficultyController {

    private static final String PROBLEM_JSON = MediaType.APPLICATION_PROBLEM_JSON_VALUE;
    private static final String JSON = MediaType.APPLICATION_JSON_VALUE;

    private final DifficultyQueryService queryService;
    private final DifficultyCommandService commandService;

    public DifficultyController(
            DifficultyQueryService queryService,
            DifficultyCommandService commandService) {
        this.queryService = queryService;
        this.commandService = commandService;
    }

    /**
     * Lista dificuldades com paginação, busca por nome e filtros de tipo e situação.
     */
    @GetMapping(produces = JSON)
    @PreAuthorize("hasAuthority('DIFFICULTIES_VIEW')")
    @Operation(operationId = "listDifficulties", summary = "Listar dificuldades")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Página de dificuldades"),
        @ApiResponse(responseCode = "400", description = "Parâmetro de listagem inválido",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "401", description = "Autenticação necessária",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "403", description = "Permissão negada",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<PageResponse<DifficultyResponse>> listDifficulties(
            @Parameter(description = "Busca por nome, a partir de 2 caracteres, sem diferenciar "
                    + "maiúsculas, minúsculas e acentos") @RequestParam(required = false) String q,
            @Parameter(description = "Filtro por tipo",
                    schema = @Schema(allowableValues = {"DISABILITY", "DISORDER", "LEARNING_DIFFICULTY", "OTHER"}))
            @RequestParam(required = false) String type,
            @Parameter(description = "Filtro de situação",
                    schema = @Schema(allowableValues = {"ATIVOS", "INATIVOS", "TODOS"}, defaultValue = "ATIVOS"))
            @RequestParam(defaultValue = "ATIVOS") String status,
            @Parameter(description = "Número da página, a partir de 0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Itens por página, de 1 a 100") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Ordenação no formato campo,direção; só name,asc é aceito",
                    schema = @Schema(allowableValues = {"name,asc"}, defaultValue = "name,asc"))
            @RequestParam(defaultValue = "name,asc") String sort) {

        return ResponseEntity.ok(PageResponse.from(
                queryService.list(q, type, status, page, size, sort).map(DifficultyResponseMapper::toResponse)));
    }

    /**
     * Lista dificuldades ativas ordenadas por nome para escolha em novos vínculos (RN-03).
     */
    @GetMapping(value = "/active", produces = JSON)
    @PreAuthorize("hasAuthority('DIFFICULTIES_VIEW')")
    @Operation(operationId = "listActiveDifficulties", summary = "Listar dificuldades ativas para novos vínculos")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista de dificuldades ativas"),
        @ApiResponse(responseCode = "401", description = "Autenticação necessária",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "403", description = "Permissão negada",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<List<DifficultyOptionResponse>> listActiveDifficulties() {
        List<DifficultyOptionResponse> active = queryService.listActive().stream()
                .map(DifficultyResponseMapper::toOptionResponse)
                .toList();
        return ResponseEntity.ok(active);
    }

    /**
     * Consulta uma dificuldade pelo identificador.
     */
    @GetMapping(value = "/{id}", produces = JSON)
    @PreAuthorize("hasAuthority('DIFFICULTIES_VIEW')")
    @Operation(operationId = "getDifficulty", summary = "Consultar uma dificuldade")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Dificuldade encontrada"),
        @ApiResponse(responseCode = "401", description = "Autenticação necessária",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "403", description = "Permissão negada",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "404", description = "Dificuldade não encontrada",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<DifficultyResponse> getDifficulty(@PathVariable UUID id) {
        return ResponseEntity.ok(DifficultyResponseMapper.toResponse(queryService.getById(id)));
    }

    /**
     * Cadastra uma dificuldade como Ativo.
     */
    @PostMapping(consumes = JSON, produces = JSON)
    @PreAuthorize("hasAuthority('DIFFICULTIES_CREATE')")
    @Operation(operationId = "createDifficulty", summary = "Cadastrar uma dificuldade")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Dificuldade cadastrada como Ativo"),
        @ApiResponse(responseCode = "400", description = "Campo inválido, com o campo em fields",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "401", description = "Autenticação necessária",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "403", description = "Permissão negada",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "409", description = "Nome já usado, com o campo em fields",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<DifficultyResponse> createDifficulty(
            @Parameter(hidden = true) @AuthenticationPrincipal SessionAuthentication authentication,
            @Valid @RequestBody DifficultyRequest request) {
        DifficultyResponse created = DifficultyResponseMapper.toResponse(
                commandService.create(request.toCommand(), authentication.user().getId()));
        return ResponseEntity.created(URI.create("/difficulties/" + created.id())).body(created);
    }

    /**
     * Edita uma dificuldade sem mudar a situação.
     */
    @PutMapping(value = "/{id}", consumes = JSON, produces = JSON)
    @PreAuthorize("hasAuthority('DIFFICULTIES_UPDATE')")
    @Operation(operationId = "updateDifficulty", summary = "Editar uma dificuldade")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Dificuldade atualizada"),
        @ApiResponse(responseCode = "400", description = "Campo inválido, com o campo em fields",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "401", description = "Autenticação necessária",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "403", description = "Permissão negada",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "404", description = "Dificuldade não encontrada",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "409", description = "Nome já usado, com o campo em fields",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<DifficultyResponse> updateDifficulty(
            @Parameter(hidden = true) @AuthenticationPrincipal SessionAuthentication authentication,
            @PathVariable UUID id,
            @Valid @RequestBody DifficultyRequest request) {
        return ResponseEntity.ok(DifficultyResponseMapper.toResponse(
                commandService.update(id, request.toCommand(), authentication.user().getId())));
    }

    /**
     * Inativa uma dificuldade.
     */
    @PostMapping(value = "/{id}/inactivate", produces = JSON)
    @PreAuthorize("hasAuthority('DIFFICULTIES_CHANGE_STATUS')")
    @Operation(operationId = "inactivateDifficulty", summary = "Inativar uma dificuldade")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Dificuldade inativada"),
        @ApiResponse(responseCode = "401", description = "Autenticação necessária",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "403", description = "Permissão negada",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "404", description = "Dificuldade não encontrada",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<DifficultyResponse> inactivateDifficulty(
            @Parameter(hidden = true) @AuthenticationPrincipal SessionAuthentication authentication,
            @PathVariable UUID id) {
        return ResponseEntity.ok(DifficultyResponseMapper.toResponse(
                commandService.inactivate(id, authentication.user().getId())));
    }

    /**
     * Reativa uma dificuldade.
     */
    @PostMapping(value = "/{id}/reactivate", produces = JSON)
    @PreAuthorize("hasAuthority('DIFFICULTIES_CHANGE_STATUS')")
    @Operation(operationId = "reactivateDifficulty", summary = "Reativar uma dificuldade")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Dificuldade reativada"),
        @ApiResponse(responseCode = "401", description = "Autenticação necessária",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "403", description = "Permissão negada",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "404", description = "Dificuldade não encontrada",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<DifficultyResponse> reactivateDifficulty(
            @Parameter(hidden = true) @AuthenticationPrincipal SessionAuthentication authentication,
            @PathVariable UUID id) {
        return ResponseEntity.ok(DifficultyResponseMapper.toResponse(
                commandService.reactivate(id, authentication.user().getId())));
    }
}
