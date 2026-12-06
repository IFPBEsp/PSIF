package br.edu.ifpb.psif.auth.web;

import java.util.Comparator;
import java.util.List;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.edu.ifpb.psif.auth.application.SessionService;
import br.edu.ifpb.psif.auth.application.SessionTokens;
import br.edu.ifpb.psif.auth.infrastructure.AuthProperties;
import br.edu.ifpb.psif.shared.error.ResourceNotFoundException;
import br.edu.ifpb.psif.users.domain.User;
import br.edu.ifpb.psif.users.domain.UserRepository;

/**
 * Disponibiliza o login simplificado das contas do seed, exclusivamente no ambiente {@code dev}.
 */
@RestController
@RequestMapping("/auth")
@Profile("dev")
@Tag(name = "AutenticacaoDev", description = "Login simplificado das contas do seed")
public class AuthDevController {

    private static final String BEARER = "Bearer";

    private final UserRepository users;
    private final SessionService sessions;
    private final AuthProperties properties;

    /**
     * Cria o controlador de autenticação de desenvolvimento.
     *
     * @param users acesso às contas
     * @param sessions serviço de sessões
     * @param properties configuração de autenticação
     */
    public AuthDevController(UserRepository users, SessionService sessions, AuthProperties properties) {
        this.users = users;
        this.sessions = sessions;
        this.properties = properties;
    }

    /**
     * Lista as contas disponíveis para o login de desenvolvimento.
     *
     * @return as contas cadastradas, ordenadas por nome
     */
    @GetMapping("/dev-users")
    @Operation(summary = "Listar as contas disponíveis para o login de desenvolvimento")
    public List<DevUserResponse> devUsers() {
        return users.findAll().stream()
                .sorted(Comparator.comparing(User::getName))
                .map(user -> new DevUserResponse(
                        user.getId(),
                        user.getName(),
                        user.getEmail(),
                        user.getRole().name(),
                        user.getStatus().name()))
                .toList();
    }

    /**
     * Autentica uma conta do seed pelo fluxo real de criação de sessão.
     *
     * @param request conta escolhida
     * @return os tokens da nova sessão
     */
    @PostMapping("/dev-login")
    @Operation(summary = "Autenticar uma conta do seed sem senha (apenas em dev)")
    public SessionResponse devLogin(@Valid @RequestBody DevLoginRequest request) {
        User user = users.findById(request.userId())
                .orElseThrow(() -> new ResourceNotFoundException("Conta não encontrada."));
        SessionTokens tokens = sessions.create(user);

        return new SessionResponse(
                tokens.accessToken(),
                tokens.refreshToken(),
                BEARER,
                properties.accessTokenTtl().toSeconds(),
                properties.inactivityTimeout().toSeconds());
    }
}
