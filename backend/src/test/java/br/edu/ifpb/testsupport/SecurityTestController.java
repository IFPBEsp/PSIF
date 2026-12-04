package br.edu.ifpb.testsupport;

import java.util.Map;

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
}
