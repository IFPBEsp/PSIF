package br.edu.ifpb.psif.auth.application;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import br.edu.ifpb.psif.TestcontainersConfiguration;
import br.edu.ifpb.psif.users.domain.UserRepository;
import br.edu.ifpb.psif.users.domain.UserRole;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de integracao da convivencia do bootstrap com o seed de desenvolvimento.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("dev")
class InitialAccountBootstrapSeedIT {

    @Autowired
    private UserRepository users;

    @Test
    void shouldKeepSeedAccountsWhenBootstrapVariablesAreAbsent() {
        long total = users.findAll().stream()
                .filter(user -> user.getRole() == UserRole.PSYCHOPEDAGOGUE)
                .count();

        assertThat(total).isEqualTo(2);
    }
}
