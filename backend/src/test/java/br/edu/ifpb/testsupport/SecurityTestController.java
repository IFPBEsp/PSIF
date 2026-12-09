package br.edu.ifpb.testsupport;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import br.edu.ifpb.psif.auth.application.SessionAuthentication;

/**
 * Endpoints usados apenas nos testes de integração para exercitar a cadeia de segurança.
 * <p>
 * Fica fora do pacote base da aplicação para não ser encontrado pela varredura de componentes.
 */
@RestController
public class SecurityTestController {

    private final AtomicInteger permissionInvocations = new AtomicInteger();

    /**
     * Rota de negócio protegida.
     *
     * @param authentication sessão autenticada
     * @return o identificador do usuário autenticado
     */
    @GetMapping("/test/business")
    public Map<String, Object> business(@AuthenticationPrincipal SessionAuthentication authentication) {
        return Map.of("userId", authentication.user().getId());
    }

    /**
     * Rota de identidade permitida durante o primeiro acesso pendente.
     *
     * @param authentication sessão autenticada
     * @return o identificador do usuário autenticado
     */
    @GetMapping("/auth/test-identity")
    public Map<String, Object> identity(@AuthenticationPrincipal SessionAuthentication authentication) {
        return Map.of("userId", authentication.user().getId());
    }

    /**
     * Expõe as autoridades publicadas na sessão autenticada.
     *
     * @param authentication sessão autenticada
     * @return os nomes das autoridades, em ordem alfabética
     */
    @GetMapping("/auth/test-authorities")
    public Map<String, Object> authorities(Authentication authentication) {
        List<String> names = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .sorted()
                .toList();

        return Map.of("authorities", names);
    }

    /**
     * Rota protegida por permissão, usada para provar o enforcement no backend.
     *
     * @return confirmação de execução
     */
    @GetMapping("/test/permission")
    @PreAuthorize("hasAuthority('STUDENTS_CREATE')")
    public Map<String, Object> permission() {
        permissionInvocations.incrementAndGet();
        return Map.of("invoked", true);
    }

    /**
     * Quantidade de execuções efetivas da rota protegida por permissão.
     *
     * @return o contador de execuções
     */
    public int permissionInvocations() {
        return permissionInvocations.get();
    }

    /**
     * Zera o contador de execuções entre testes.
     */
    public void resetPermissionInvocations() {
        permissionInvocations.set(0);
    }
}
