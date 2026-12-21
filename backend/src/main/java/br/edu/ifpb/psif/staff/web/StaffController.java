package br.edu.ifpb.psif.staff.web;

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

import org.springframework.http.CacheControl;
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
import br.edu.ifpb.psif.shared.pagination.PageResponse;
import br.edu.ifpb.psif.staff.application.StaffCommandService;
import br.edu.ifpb.psif.staff.application.StaffQueryService;

/**
 * Endpoints REST da equipe (T23): as contas com o perfil Psicopedagoga.
 * <p>
 * A redefinição de senha de outra pessoa fica em {@code POST /users/{id}/password-reset}.
 */
@RestController
@RequestMapping("/staff")
@Tag(name = "Equipe", description = "Cadastro da equipe com o perfil Psicopedagoga (T23)")
public class StaffController {

    private static final String PROBLEM_JSON = MediaType.APPLICATION_PROBLEM_JSON_VALUE;
    private static final String JSON = MediaType.APPLICATION_JSON_VALUE;

    private final StaffQueryService queryService;
    private final StaffCommandService commandService;

    public StaffController(StaffQueryService queryService, StaffCommandService commandService) {
        this.queryService = queryService;
        this.commandService = commandService;
    }

    /**
     * Lista a equipe com paginação, busca e filtro de situação.
     */
    @GetMapping(produces = JSON)
    @PreAuthorize("hasAuthority('STAFF_VIEW')")
    @Operation(operationId = "listStaff", summary = "Listar a equipe")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Página de pessoas da equipe"),
        @ApiResponse(responseCode = "400", description = "Parâmetro de listagem inválido",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "401", description = "Autenticação necessária",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "403", description = "Permissão negada",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<PageResponse<StaffMemberResponse>> listStaff(
            @Parameter(description = "Busca por nome ou e-mail, a partir de 2 caracteres, sem diferenciar "
                    + "maiúsculas, minúsculas e acentos") @RequestParam(required = false) String q,
            @Parameter(description = "Filtro de situação; ATIVOS inclui quem aguarda o primeiro acesso",
                    schema = @Schema(allowableValues = {"ATIVOS", "INATIVOS", "TODOS"}, defaultValue = "ATIVOS"))
            @RequestParam(defaultValue = "ATIVOS") String status,
            @Parameter(description = "Número da página, a partir de 0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Itens por página, de 1 a 100") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Ordenação no formato campo,direção; só name,asc é aceito",
                    schema = @Schema(allowableValues = {"name,asc"}, defaultValue = "name,asc"))
            @RequestParam(defaultValue = "name,asc") String sort) {

        return ResponseEntity.ok(PageResponse.from(
                queryService.list(q, status, page, size, sort).map(StaffMemberResponseMapper::toResponse)));
    }

    /**
     * Lista os cargos já usados pela equipe, para a sugestão do campo Cargo.
     */
    @GetMapping(value = "/job-titles", produces = JSON)
    @PreAuthorize("hasAuthority('STAFF_VIEW')")
    @Operation(operationId = "listStaffJobTitles", summary = "Listar os cargos já usados pela equipe")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Cargos sem repetição, em ordem alfabética"),
        @ApiResponse(responseCode = "401", description = "Autenticação necessária",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "403", description = "Permissão negada",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<List<String>> listStaffJobTitles() {
        return ResponseEntity.ok(queryService.listJobTitles());
    }

    /**
     * Consulta uma pessoa da equipe pelo identificador.
     */
    @GetMapping(value = "/{id}", produces = JSON)
    @PreAuthorize("hasAuthority('STAFF_VIEW')")
    @Operation(operationId = "getStaffMember", summary = "Consultar uma pessoa da equipe")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Pessoa encontrada"),
        @ApiResponse(responseCode = "401", description = "Autenticação necessária",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "403", description = "Permissão negada",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "404", description = "Pessoa não encontrada ou de outro perfil",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<StaffMemberResponse> getStaffMember(@PathVariable UUID id) {
        return ResponseEntity.ok(StaffMemberResponseMapper.toResponse(queryService.getById(id)));
    }

    /**
     * Cadastra uma pessoa da equipe e devolve a senha provisória uma única vez, sem cache.
     */
    @PostMapping(consumes = JSON, produces = JSON)
    @PreAuthorize("hasAuthority('STAFF_CREATE')")
    @Operation(operationId = "createStaffMember", summary = "Cadastrar uma pessoa da equipe")
    @ApiResponses({
        @ApiResponse(responseCode = "201",
                description = "Pessoa cadastrada aguardando o primeiro acesso; a senha provisória volta só aqui"),
        @ApiResponse(responseCode = "400", description = "Campo inválido, com o campo em fields",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "401", description = "Autenticação necessária",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "403", description = "Permissão negada",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "409", description = "E-mail já usado por outra conta, com o campo em fields",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<CreatedStaffMemberResponse> createStaffMember(
            @Parameter(hidden = true) @AuthenticationPrincipal SessionAuthentication authentication,
            @Valid @RequestBody CreateStaffMemberRequest request) {
        CreatedStaffMemberResponse created = StaffMemberResponseMapper.toResponse(
                commandService.create(request.toCommand(), request.password(), authentication.user().getId()));
        return ResponseEntity.created(URI.create("/staff/" + created.member().id()))
                .cacheControl(CacheControl.noStore())
                .body(created);
    }

    /**
     * Edita nome, cargo e e-mail, sem mudar a situação nem a senha.
     */
    @PutMapping(value = "/{id}", consumes = JSON, produces = JSON)
    @PreAuthorize("hasAuthority('STAFF_UPDATE')")
    @Operation(operationId = "updateStaffMember", summary = "Editar uma pessoa da equipe")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Pessoa atualizada"),
        @ApiResponse(responseCode = "400", description = "Campo inválido, com o campo em fields",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "401", description = "Autenticação necessária",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "403", description = "Permissão negada",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "404", description = "Pessoa não encontrada ou de outro perfil",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "409", description = "E-mail já usado por outra conta, com o campo em fields",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<StaffMemberResponse> updateStaffMember(
            @Parameter(hidden = true) @AuthenticationPrincipal SessionAuthentication authentication,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateStaffMemberRequest request) {
        return ResponseEntity.ok(StaffMemberResponseMapper.toResponse(
                commandService.update(id, request.toCommand(), authentication.user().getId())));
    }

    /**
     * Inativa uma pessoa da equipe e encerra as sessões dela.
     */
    @PostMapping(value = "/{id}/inactivate", produces = JSON)
    @PreAuthorize("hasAuthority('STAFF_CHANGE_STATUS')")
    @Operation(operationId = "inactivateStaffMember", summary = "Inativar uma pessoa da equipe")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Pessoa Inativa"),
        @ApiResponse(responseCode = "401", description = "Autenticação necessária",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "403", description = "Permissão negada",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "404", description = "Pessoa não encontrada ou de outro perfil",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "422",
                description = "A própria conta (RN-07) ou a última pessoa Ativa (RN-06), sem fields",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<StaffMemberResponse> inactivateStaffMember(
            @Parameter(hidden = true) @AuthenticationPrincipal SessionAuthentication authentication,
            @PathVariable UUID id) {
        return ResponseEntity.ok(StaffMemberResponseMapper.toResponse(
                commandService.inactivate(id, authentication.user().getId())));
    }

    /**
     * Reativa uma pessoa da equipe.
     */
    @PostMapping(value = "/{id}/reactivate", produces = JSON)
    @PreAuthorize("hasAuthority('STAFF_CHANGE_STATUS')")
    @Operation(operationId = "reactivateStaffMember", summary = "Reativar uma pessoa da equipe")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Pessoa Ativa, ou aguardando o primeiro acesso"),
        @ApiResponse(responseCode = "401", description = "Autenticação necessária",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "403", description = "Permissão negada",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "404", description = "Pessoa não encontrada ou de outro perfil",
                content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<StaffMemberResponse> reactivateStaffMember(
            @Parameter(hidden = true) @AuthenticationPrincipal SessionAuthentication authentication,
            @PathVariable UUID id) {
        return ResponseEntity.ok(StaffMemberResponseMapper.toResponse(
                commandService.reactivate(id, authentication.user().getId())));
    }
}
