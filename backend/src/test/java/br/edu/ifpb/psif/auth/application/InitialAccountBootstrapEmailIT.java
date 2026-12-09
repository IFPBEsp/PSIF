package br.edu.ifpb.psif.auth.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import br.edu.ifpb.psif.TestcontainersConfiguration;
import br.edu.ifpb.psif.auth.infrastructure.AuthProperties;
import br.edu.ifpb.psif.users.domain.UserRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes de integracao da regra de dominio de e-mail no bootstrap da primeira conta.
 */
@SpringBootTest(properties = {
        "psif.auth.jwt-secret=segredo-de-teste-com-no-minimo-32-bytes",
        "psif.auth.bootstrap.enabled=false",
        "psif.auth.bootstrap.name=Ana Paula Ferreira",
        "psif.auth.bootstrap.email=fulana@gmail.com",
        "psif.auth.bootstrap.password=Senha@123",
        "psif.auth.bootstrap.job-title=Psicopedagoga"
})
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("production")
class InitialAccountBootstrapEmailIT {

    @Autowired
    private InitialAccountBootstrap bootstrap;

    @Autowired
    private AuthProperties properties;

    @Autowired
    private UserRepository users;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void cleanDatabase() {
        jdbcTemplate.update("DELETE FROM user_sessions");
        jdbcTemplate.update("DELETE FROM users");
    }

    @Test
    void shouldRejectEmailOutsideInstitutionalDomainWithoutCreatingAccount() {
        assertThatThrownBy(() -> bootstrap.bootstrap(properties.bootstrap()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("AUTH_INITIAL_ADMIN_EMAIL")
                .hasMessageContaining("@ifpb.edu.br");

        assertThat(users.count()).isZero();
    }

    @Test
    void shouldNormalizeEmailBeforeSaving() {
        bootstrap.bootstrap(new AuthProperties.Bootstrap(
                "  Ana Paula Ferreira  ",
                "  Fulana@IFPB.EDU.BR  ",
                "Senha@123",
                "  Psicopedagoga  "));

        String storedEmail = jdbcTemplate.queryForObject(
                "SELECT email FROM users WHERE role = 'PSYCHOPEDAGOGUE'", String.class);
        String storedName = jdbcTemplate.queryForObject(
                "SELECT name FROM users WHERE role = 'PSYCHOPEDAGOGUE'", String.class);

        assertThat(storedEmail).isEqualTo("fulana@ifpb.edu.br");
        assertThat(storedName).isEqualTo("Ana Paula Ferreira");
    }
}
