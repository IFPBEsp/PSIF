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
 * Testes de integracao da rejeicao de senha fora da regra no bootstrap.
 */
@SpringBootTest(properties = {
        "psif.auth.jwt-secret=segredo-de-teste-com-no-minimo-32-bytes",
        "psif.auth.bootstrap.enabled=false",
        "psif.auth.bootstrap.name=Ana Paula Ferreira",
        "psif.auth.bootstrap.email=psicopedagoga@ifpb.edu.br",
        "psif.auth.bootstrap.password=senha",
        "psif.auth.bootstrap.job-title=Psicopedagoga"
})
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("production")
class InitialAccountBootstrapPasswordIT {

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
    void shouldRejectPasswordOutsideRuleWithoutCreatingAccount() {
        assertThatThrownBy(() -> bootstrap.bootstrap(properties.bootstrap()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("AUTH_INITIAL_ADMIN_PASSWORD");

        assertThat(users.count()).isZero();
    }
}
