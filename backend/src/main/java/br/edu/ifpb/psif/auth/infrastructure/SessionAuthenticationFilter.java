package br.edu.ifpb.psif.auth.infrastructure;

import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import br.edu.ifpb.psif.auth.application.AccessTokenService;
import br.edu.ifpb.psif.auth.application.AuthFailure;
import br.edu.ifpb.psif.auth.application.AuthFailureException;
import br.edu.ifpb.psif.auth.application.SessionAuthentication;
import br.edu.ifpb.psif.auth.application.SessionService;
import br.edu.ifpb.psif.auth.application.TokenClaims;
import br.edu.ifpb.psif.shared.error.ProblemResponseWriter;
import br.edu.ifpb.psif.users.domain.Permission;
import br.edu.ifpb.psif.users.domain.RolePermissions;

/**
 * Valida o token de acesso e a sessão persistida no servidor a cada requisição autenticada.
 * <p>
 * Diferencia os estados de sessão encerrada e acesso desativado pelo {@code type} do
 * {@code ProblemDetail} e bloqueia rotas de negócio quando o primeiro acesso ainda está pendente.
 */
@Component
public class SessionAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";

    private static final String IDENTITY_PATH_PREFIX = "/auth/";

    private final AccessTokenService accessTokens;
    private final SessionService sessions;
    private final ProblemResponseWriter problems;

    /**
     * Cria o filtro de autenticação da sessão.
     *
     * @param accessTokens validador do token de acesso
     * @param sessions validador da sessão persistida
     * @param problems escritor de respostas de erro
     */
    public SessionAuthenticationFilter(
            AccessTokenService accessTokens, SessionService sessions, ProblemResponseWriter problems) {
        this.accessTokens = accessTokens;
        this.sessions = sessions;
        this.problems = problems;
    }

    /**
     * Autentica a requisição quando há token e aplica o bloqueio de primeiro acesso pendente.
     *
     * @param request requisição atual
     * @param response resposta HTTP
     * @param filterChain continuidade da cadeia de filtros
     * @throws ServletException quando a cadeia falha
     * @throws IOException quando a resposta não pode ser escrita
     */
    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String token = bearerToken(request);
        if (token == null) {
            filterChain.doFilter(request, response);
            return;
        }

        SessionAuthentication authentication;
        try {
            TokenClaims claims = accessTokens.decode(token);
            authentication = sessions.authenticate(claims);
        } catch (AuthFailureException exception) {
            SecurityContextHolder.clearContext();
            writeFailure(request, response, exception.getFailure());
            return;
        } catch (JwtException | IllegalArgumentException exception) {
            SecurityContextHolder.clearContext();
            filterChain.doFilter(request, response);
            return;
        }

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(new UsernamePasswordAuthenticationToken(
                authentication, null, authorities(authentication)));
        SecurityContextHolder.setContext(context);

        if (authentication.user().isAwaitingFirstAccess() && !isIdentityPath(request)) {
            SecurityContextHolder.clearContext();
            writeFailure(request, response, AuthFailure.FIRST_ACCESS_REQUIRED);
            return;
        }

        filterChain.doFilter(request, response);
    }

    private void writeFailure(HttpServletRequest request, HttpServletResponse response, AuthFailure failure)
            throws IOException {
        problems.write(
                request,
                response,
                failure.getStatus(),
                URI.create(failure.getType()),
                failure.getTitle(),
                failure.getDetail());
    }

    private String bearerToken(HttpServletRequest request) {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith(BEARER_PREFIX)) {
            return null;
        }

        String token = header.substring(BEARER_PREFIX.length()).trim();
        return token.isEmpty() ? null : token;
    }

    private List<SimpleGrantedAuthority> authorities(SessionAuthentication authentication) {
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_" + authentication.user().getRole().name()));

        if (!authentication.user().isAwaitingFirstAccess()) {
            RolePermissions.forRole(authentication.user().getRole()).stream()
                    .map(Permission::name)
                    .map(SimpleGrantedAuthority::new)
                    .forEach(authorities::add);
        }

        return authorities;
    }

    private boolean isIdentityPath(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path != null && (path.equals("/auth") || path.startsWith(IDENTITY_PATH_PREFIX));
    }
}
