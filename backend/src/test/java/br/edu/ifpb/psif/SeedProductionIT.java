package br.edu.ifpb.psif;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de integracao que garantem que os dados de desenvolvimento nao carregam fora do ambiente dev.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("production")
class SeedProductionIT {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @ParameterizedTest
    @ValueSource(strings = {
            "users", "courses", "difficulties", "school_classes", "teachers", "students", "guardians",
            "student_class_enrollments", "student_guardians", "guardian_access_authorizations",
            "teacher_class_assignments", "student_difficulties"
    })
    void shouldLeaveTableEmptyOutsideDevelopment(String table) {
        Integer total = jdbcTemplate.queryForObject("SELECT count(*) FROM " + table, Integer.class);

        assertThat(total).isZero();
    }

    @Test
    void shouldNotInstallPgcryptoOutsideDevelopment() {
        Integer total = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM pg_extension WHERE extname = 'pgcrypto'", Integer.class);

        assertThat(total).isZero();
    }
}
