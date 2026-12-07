package br.edu.ifpb.psif.users.web;

import java.util.UUID;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.edu.ifpb.psif.auth.application.SessionAuthentication;
import br.edu.ifpb.psif.users.application.CredentialService;

/**
 * Expõe a redefinição de senha por terceiro para a Psicopedagoga autorizada.
 */
@RestController
@RequestMapping("/users")
@Tag(name = "Usuarios", description = "Gestão de credenciais das contas")
public class UserCredentialController {

    private final CredentialService credentials;

    /**
     * Cria o controlador de credenciais.
     *
     * @param credentials serviço de credenciais
     */
    public UserCredentialController(CredentialService credentials) {
        this.credentials = credentials;
    }

    /**
     * Redefine a senha do alvo e devolve a senha provisória uma única vez.
     *
     * @param authentication sessão autenticada da Psicopedagoga
     * @param id conta que terá a senha redefinida
     * @param request senha provisória opcional
     * @return a senha provisória, sem permitir cache da resposta
     */
    @PostMapping(value = "/{id}/password-reset", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Redefinir a senha de outro usuário")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Senha redefinida; a provisória é exibida uma única vez",
                content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                        schema = @Schema(implementation = PasswordResetResponse.class))),
        @ApiResponse(responseCode = "403", description = "Sem a permissão USERS_RESET_PASSWORD",
                content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                        schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "404", description = "Usuário não encontrado",
                content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                        schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "422", description = "Senha inválida, conta inativa ou auto-redefinição",
                content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                        schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PreAuthorize("hasAuthority('USERS_RESET_PASSWORD')")
    public ResponseEntity<PasswordResetResponse> resetPassword(
            @Parameter(hidden = true) @AuthenticationPrincipal SessionAuthentication authentication,
            @PathVariable UUID id,
            @RequestBody(required = false) PasswordResetRequest request) {

        String password = credentials.resetPassword(
                authentication.user().getId(), id, request == null ? null : request.password());

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(new PasswordResetResponse(password));
    }
}
