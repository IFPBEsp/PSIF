package br.edu.ifpb.psif.auth.infrastructure;

import jakarta.annotation.PostConstruct;

import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/**
 * Valida a configuração de autenticação na inicialização.
 * <p>
 * Fora do perfil {@code dev}, o segredo HS256 precisa ter ao menos 32 bytes para sustentar a
 * assinatura do token de acesso.
 */
@Component
public class AuthConfigurationCheck {

    private static final int MINIMUM_SECRET_BYTES = 32;

    private final AuthProperties properties;
    private final Environment environment;

    /**
     * Cria o validador de configuração.
     *
     * @param properties configuração de autenticação
     * @param environment ambiente ativo
     */
    public AuthConfigurationCheck(AuthProperties properties, Environment environment) {
        this.properties = properties;
        this.environment = environment;
    }

    /**
     * Falha a inicialização quando o segredo é inválido para o ambiente.
     */
    @PostConstruct
    public void validate() {
        int length = properties.secretBytes().length;

        if (length == 0) {
            throw new IllegalStateException("AUTH_JWT_SECRET não está definido.");
        }

        if (!isDev() && length < MINIMUM_SECRET_BYTES) {
            throw new IllegalStateException(
                    "AUTH_JWT_SECRET precisa ter ao menos " + MINIMUM_SECRET_BYTES + " bytes fora do ambiente dev.");
        }
    }

    private boolean isDev() {
        for (String profile : environment.getActiveProfiles()) {
            if ("dev".equals(profile)) {
                return true;
            }
        }

        return false;
    }
}
