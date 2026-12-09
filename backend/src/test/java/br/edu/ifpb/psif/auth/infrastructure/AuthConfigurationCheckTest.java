package br.edu.ifpb.psif.auth.infrastructure;

import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes da validação de configuração da autenticação.
 */
class AuthConfigurationCheckTest {

    private static final String SHORT_SECRET = "segredo-curto";

    private static final String STRONG_SECRET = "segredo-de-teste-com-no-minimo-32-bytes";

    @Test
    void shouldRejectMissingSecret() {
        AuthConfigurationCheck check = check("", "production");

        assertThatThrownBy(check::validate)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("AUTH_JWT_SECRET");
    }

    @Test
    void shouldRejectShortSecretOutsideDev() {
        AuthConfigurationCheck check = check(SHORT_SECRET, "production");

        assertThatThrownBy(check::validate)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("32 bytes");
    }

    @Test
    void shouldAcceptShortSecretInDev() {
        AuthConfigurationCheck check = check(SHORT_SECRET, "dev");

        assertThatCode(check::validate).doesNotThrowAnyException();
    }

    @Test
    void shouldAcceptStrongSecretOutsideDev() {
        AuthConfigurationCheck check = check(STRONG_SECRET, "production");

        assertThatCode(check::validate).doesNotThrowAnyException();
    }

    private AuthConfigurationCheck check(String secret, String profile) {
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles(profile);
        AuthProperties properties = new AuthProperties(
                secret,
                Duration.ofMinutes(10),
                Duration.ofHours(2),
                Duration.ofMinutes(1),
                Duration.ofSeconds(30),
                new AuthProperties.Bootstrap("Ana", "ana@ifpb.edu.br", "Senha@123", "Psicopedagoga"));

        return new AuthConfigurationCheck(properties, environment);
    }
}
