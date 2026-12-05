package br.edu.ifpb.psif.auth.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import br.edu.ifpb.psif.TestcontainersConfiguration;
import br.edu.ifpb.psif.auth.infrastructure.AuthProperties;
import br.edu.ifpb.psif.users.domain.User;
import br.edu.ifpb.psif.users.domain.UserRepository;
import br.edu.ifpb.psif.users.domain.UserRole;
import br.edu.ifpb.psif.users.domain.UserStatus;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de integracao do bootstrap da primeira conta Psicopedagoga.
 */
@SpringBootTest(properties = {
        "psif.auth.jwt-secret=segredo-de-teste-com-no-minimo-32-bytes",
        "psif.auth.bootstrap.enabled=false",
        "psif.auth.bootstrap.name=Ana Paula Ferreira",
        "psif.auth.bootstrap.email=psicopedagoga@ifpb.edu.br",
        "psif.auth.bootstrap.password=Senha@123",
        "psif.auth.bootstrap.job-title=Psicopedagoga"
})
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("production")
class InitialAccountBootstrapIT {

    @Autowired
    private InitialAccountBootstrap bootstrap;

    @Autowired
    private AuthProperties properties;

    @Autowired
    private UserRepository users;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void cleanDatabase() {
        jdbcTemplate.update("DELETE FROM user_sessions");
        jdbcTemplate.update("DELETE FROM users");
    }

    @Test
    void shouldCreateFirstPsychopedagogueOnce() {
        bootstrap.bootstrap(properties.bootstrap());
        bootstrap.bootstrap(properties.bootstrap());

        assertThat(users.count()).isEqualTo(1);
        User account = users.findByEmailIgnoreCase("psicopedagoga@ifpb.edu.br").orElseThrow();
        assertThat(account.getRole()).isEqualTo(UserRole.PSYCHOPEDAGOGUE);
        assertThat(account.getStatus()).isEqualTo(UserStatus.AWAITING_FIRST_ACCESS);
        assertThat(account.getJobTitle()).isEqualTo("Psicopedagoga");
        assertThat(account.getFirstAccessCompletedAt()).isNull();
        assertThat(account.getPasswordHash()).startsWith("{bcrypt}");
        assertThat(passwordEncoder.matches("Senha@123", account.getPasswordHash())).isTrue();
    }

    @Test
    void shouldNotCreateAnotherAccountWhenOneAlreadyExists() {
        bootstrap.bootstrap(properties.bootstrap());

        bootstrap.bootstrap(new AuthProperties.Bootstrap(
                "Outra Pessoa", "outra@ifpb.edu.br", "Outra123", "Assistente estudantil"));

        assertThat(users.count()).isEqualTo(1);
    }
}
