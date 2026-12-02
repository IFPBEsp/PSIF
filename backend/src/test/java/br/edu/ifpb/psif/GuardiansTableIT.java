package br.edu.ifpb.psif;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes de integracao das restricoes da tabela de responsaveis.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
@ActiveProfiles("production")
class GuardiansTableIT {

    private static final String INSERT_CONTACT =
            "INSERT INTO guardians (name, relationship, phone) VALUES (?, ?, ?)";

    private static final String INSERT_WITH_ACCOUNT =
            "INSERT INTO guardians (user_id, name, relationship, phone) VALUES (?, ?, ?, ?)";

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldAcceptGuardianThatIsOnlyAContact() {
        jdbcTemplate.update(INSERT_CONTACT, "Maria Souza", "MOTHER", "(83) 99999-0000");

        Integer withoutAccount = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM guardians WHERE user_id IS NULL", Integer.class);

        assertThat(withoutAccount).isEqualTo(1);
    }

    @Test
    void shouldAcceptSeveralGuardiansWithoutAccount() {
        jdbcTemplate.update(INSERT_CONTACT, "Maria Souza", "MOTHER", "(83) 99999-0000");
        jdbcTemplate.update(INSERT_CONTACT, "Jose Souza", "FATHER", "(83) 98888-0000");

        Integer total = jdbcTemplate.queryForObject("SELECT count(*) FROM guardians", Integer.class);

        assertThat(total).isEqualTo(2);
    }

    @Test
    void shouldRejectSameUserAsTwoGuardians() {
        UUID userId = DatabaseTestSupport.insertUser(jdbcTemplate, "GUARDIAN", "resp@email.com");
        jdbcTemplate.update(INSERT_WITH_ACCOUNT, userId, "Maria Souza", "MOTHER", "(83) 99999-0000");

        assertThatThrownBy(() -> jdbcTemplate.update(
                INSERT_WITH_ACCOUNT, userId, "Maria Souza", "MOTHER", "(83) 99999-0000"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldRejectUnknownRelationship() {
        assertThatThrownBy(() -> jdbcTemplate.update(
                INSERT_CONTACT, "Maria Souza", "NEIGHBOR", "(83) 99999-0000"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldRejectBlankPhone() {
        assertThatThrownBy(() -> jdbcTemplate.update(INSERT_CONTACT, "Maria Souza", "MOTHER", "  "))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
