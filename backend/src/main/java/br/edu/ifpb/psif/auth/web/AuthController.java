package br.edu.ifpb.psif.auth.web;

import java.util.List;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.edu.ifpb.psif.auth.application.AuthenticationService;
import br.edu.ifpb.psif.auth.application.SessionAuthentication;
import br.edu.ifpb.psif.auth.application.SessionService;
import br.edu.ifpb.psif.auth.application.SessionTokens;
import br.edu.ifpb.psif.auth.infrastructure.AuthProperties;
import br.edu.ifpb.psif.users.domain.Permission;
import br.edu.ifpb.psif.users.domain.RolePermissions;
import br.edu.ifpb.psif.users.domain.User;

/**
 * Expõe login, renovação, logout e consulta da identidade da sessão atual.
 */
@RestController
@RequestMapping("/auth")
@Tag(name = "Autenticacao", description = "Login, renovação de sessão, logout e identidade atual")
public class AuthController {

    private static final String BEARER = "Bearer";

    private final AuthenticationService authentication;
    private final SessionService sessions;
    private final AuthProperties properties;

    /**
     * Cria o controlador de autenticação.
     *
     * @param authentication serviço de autenticação
     * @param sessions serviço de sessões
     * @param properties configuração de autenticação
     */
    public AuthController(
            AuthenticationService authentication, SessionService sessions, AuthProperties properties) {
        this.authentication = authentication;
        this.sessions = sessions;
        this.properties = properties;
    }

    /**
     * Autentica a conta e cria uma sessão.
     *
     * @param request credenciais informadas
     * @return os tokens da nova sessão
     */
    @PostMapping("/login")
    @Operation(summary = "Autenticar com e-mail e senha")
    public SessionResponse login(@Valid @RequestBody LoginRequest request) {
        return response(authentication.login(request.email(), request.password()));
    }

    /**
     * Renova o acesso rotacionando o refresh token.
     *
     * @param request refresh token vigente
     * @return os novos tokens da sessão
     */
    @PostMapping("/refresh")
    @Operation(summary = "Renovar o token de acesso")
    public SessionResponse refresh(@Valid @RequestBody RefreshRequest request) {
        return response(sessions.refresh(request.refreshToken()));
    }

    /**
     * Encerra a sessão atual.
     *
     * @param authentication sessão autenticada
     * @return resposta sem conteúdo
     */
    @PostMapping("/logout")
    @Operation(summary = "Encerrar a sessão atual")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> logout(
            @Parameter(hidden = true) @AuthenticationPrincipal SessionAuthentication authentication) {
        sessions.logout(authentication.session().getId());

        return ResponseEntity.noContent().build();
    }

    /**
     * Encerra as demais sessões ativas do usuário, preservando a sessão atual.
     *
     * @param authentication sessão autenticada
     */
    @PostMapping("/sessions/revoke-others")
    @Operation(summary = "Encerrar as outras sessões do usuário autenticado")
    @SecurityRequirement(name = "bearerAuth")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revokeOtherSessions(
            @Parameter(hidden = true) @AuthenticationPrincipal SessionAuthentication authentication) {
        sessions.revokeOtherSessions(
                authentication.user().getId(), authentication.session().getId());
    }

    /**
     * Consulta a identidade da sessão atual.
     *
     * @param authentication sessão autenticada
     * @return os dados do usuário autenticado
     */
    @GetMapping("/me")
    @Operation(summary = "Consultar a identidade do usuário autenticado")
    @SecurityRequirement(name = "bearerAuth")
    public UserIdentityResponse me(
            @Parameter(hidden = true) @AuthenticationPrincipal SessionAuthentication authentication) {
        User user = authentication.user();

        return new UserIdentityResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name(),
                user.getJobTitle(),
                user.getStatus().name(),
                permissions(user));
    }

    private List<String> permissions(User user) {
        if (user.isAwaitingFirstAccess()) {
            return List.of();
        }

        return RolePermissions.forRole(user.getRole()).stream()
                .map(Permission::name)
                .toList();
    }

    private SessionResponse response(SessionTokens tokens) {
        return new SessionResponse(
                tokens.accessToken(),
                tokens.refreshToken(),
                BEARER,
                properties.accessTokenTtl().toSeconds(),
                properties.inactivityTimeout().toSeconds());
    }
}
