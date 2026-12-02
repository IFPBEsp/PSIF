package br.edu.ifpb.psif;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de integracao dos dados de desenvolvimento carregados no contexto dev.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("dev")
class SeedDevIT {

    private static final String ADULT = "s.birth_date <= (CURRENT_DATE - INTERVAL '18 years')::date";

    private static final String MINOR = "s.birth_date > (CURRENT_DATE - INTERVAL '18 years')::date";

    private static final String HAS_GUARDIAN =
            "EXISTS (SELECT 1 FROM student_guardians sg WHERE sg.student_id = s.id AND sg.unlinked_at IS NULL)";

    private static final String HAS_AUTHORIZATION =
            "EXISTS (SELECT 1 FROM guardian_access_authorizations a WHERE a.student_id = s.id AND a.revoked_at IS NULL)";

    private static final String HAS_DIFFICULTY =
            "EXISTS (SELECT 1 FROM student_difficulties d WHERE d.student_id = s.id)";

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private int count(String sql, Object... args) {
        return jdbcTemplate.queryForObject(sql, Integer.class, args);
    }

    @Test
    void shouldCreateActiveUserForEachProfile() {
        assertThat(count("SELECT count(DISTINCT role) FROM users WHERE status = 'ACTIVE'")).isEqualTo(4);
    }

    @Test
    void shouldStoreKnownPasswordAsBcryptHashForEveryUser() {
        assertThat(count("SELECT count(*) FROM users WHERE password_hash <> ('{bcrypt}' || crypt('Senha@123', substring(password_hash from 9)))"))
                .isZero();
        assertThat(count("SELECT count(*) FROM users WHERE password_hash NOT LIKE '{bcrypt}$2a$%'")).isZero();
    }

    @Test
    void shouldHaveGuardianWithAccountLinkedToMoreThanOneStudent() {
        assertThat(count("SELECT count(*) FROM (SELECT g.id FROM guardians g "
                + "JOIN student_guardians sg ON sg.guardian_id = g.id AND sg.unlinked_at IS NULL "
                + "WHERE g.user_id IS NOT NULL GROUP BY g.id HAVING count(*) > 1) t")).isEqualTo(1);
    }

    @Test
    void shouldCoverTwoSchoolYears() {
        assertThat(count("SELECT count(DISTINCT school_year) FROM school_classes")).isEqualTo(2);
    }

    @Test
    void shouldLinkTeachersToClassesWithSubject() {
        assertThat(count("SELECT count(*) FROM teacher_class_assignments "
                + "WHERE unlinked_at IS NULL AND btrim(subject) <> ''")).isEqualTo(4);
    }

    @Test
    void shouldCoverActiveAndInactiveStudents() {
        assertThat(count("SELECT count(DISTINCT status) FROM students")).isEqualTo(2);
    }

    @Test
    void shouldCoverStudentsWithAndWithoutDifficulty() {
        assertThat(count("SELECT count(*) FROM students s WHERE " + HAS_DIFFICULTY)).isEqualTo(4);
        assertThat(count("SELECT count(*) FROM students s WHERE NOT " + HAS_DIFFICULTY)).isEqualTo(3);
    }

    @Test
    void shouldCoverStudentsWithAndWithoutGuardian() {
        assertThat(count("SELECT count(*) FROM students s WHERE " + HAS_GUARDIAN)).isEqualTo(6);
        assertThat(count("SELECT count(*) FROM students s WHERE NOT " + HAS_GUARDIAN + " AND " + ADULT))
                .isEqualTo(1);
    }

    @Test
    void shouldHaveStudentTurningEighteenWithinThirtyDaysWithGuardianAccount() {
        assertThat(count("SELECT count(*) FROM students s "
                + "WHERE (s.birth_date + INTERVAL '18 years')::date BETWEEN CURRENT_DATE AND CURRENT_DATE + 30 "
                + "AND EXISTS (SELECT 1 FROM student_guardians sg JOIN guardians g ON g.id = sg.guardian_id "
                + "WHERE sg.student_id = s.id AND sg.unlinked_at IS NULL AND g.user_id IS NOT NULL)")).isEqualTo(1);
    }

    @Test
    void shouldHaveAdultsWithAndWithoutAuthorization() {
        assertThat(count("SELECT count(*) FROM students s WHERE " + ADULT + " AND " + HAS_AUTHORIZATION))
                .isEqualTo(1);
        assertThat(count("SELECT count(*) FROM students s WHERE " + ADULT + " AND NOT " + HAS_AUTHORIZATION
                + " AND " + HAS_GUARDIAN)).isEqualTo(1);
    }

    @Test
    void shouldReadAccentedSeedDataWithoutCorruption() {
        assertThat(count("SELECT count(*) FROM users WHERE name = ?", "S\u00f4nia Pereira")).isEqualTo(1);
        assertThat(count("SELECT count(*) FROM students WHERE city = ?", "Rem\u00edgio")).isEqualTo(1);
    }

    @Test
    void shouldFindAccentedSeedDataIgnoringAccents() {
        assertThat(count("SELECT count(*) FROM difficulties "
                + "WHERE lower(immutable_unaccent(name)) = 'deficiencia visual'")).isEqualTo(1);
    }

    @Test
    void shouldKeepEveryActiveStudentInAnActiveClass() {
        assertThat(count("SELECT count(*) FROM students s "
                + "JOIN student_class_enrollments h ON h.student_id = s.id AND h.ended_at IS NULL "
                + "JOIN school_classes k ON k.id = h.school_class_id "
                + "WHERE s.status = 'ACTIVE' AND k.status <> 'ACTIVE'")).isZero();
    }

    @Test
    void shouldGiveEveryStudentACurrentClass() {
        assertThat(count("SELECT count(*) FROM students s WHERE NOT EXISTS ("
                + "SELECT 1 FROM student_class_enrollments h WHERE h.student_id = s.id AND h.ended_at IS NULL)"))
                .isZero();
    }

    @Test
    void shouldGiveEveryMinorAtLeastOneGuardian() {
        assertThat(count("SELECT count(*) FROM students s WHERE " + MINOR + " AND NOT " + HAS_GUARDIAN)).isZero();
    }

    @Test
    void shouldHaveTeachersThatLostAClassWithActiveStudents() {
        assertThat(count("SELECT count(*) FROM teacher_class_assignments a "
                + "WHERE a.unlinked_at IS NOT NULL AND NOT EXISTS ("
                + "SELECT 1 FROM teacher_class_assignments b WHERE b.teacher_id = a.teacher_id "
                + "AND b.school_class_id = a.school_class_id AND b.unlinked_at IS NULL)")).isEqualTo(2);
        assertThat(count("SELECT count(*) FROM teacher_class_assignments a "
                + "JOIN student_class_enrollments h ON h.school_class_id = a.school_class_id AND h.ended_at IS NULL "
                + "JOIN students s ON s.id = h.student_id AND s.status = 'ACTIVE' "
                + "WHERE a.unlinked_at IS NOT NULL AND NOT EXISTS ("
                + "SELECT 1 FROM teacher_class_assignments b WHERE b.teacher_id = a.teacher_id "
                + "AND b.school_class_id = a.school_class_id AND b.unlinked_at IS NULL)")).isEqualTo(2);
    }

    @Test
    void shouldInactivateTeachersAndStudentsOnlyOnTheirOwnTable() {
        assertThat(count("SELECT count(*) FROM users WHERE role IN ('TEACHER', 'STUDENT') AND status = 'INACTIVE'"))
                .isZero();
        assertThat(count("SELECT count(*) FROM students WHERE status = 'INACTIVE'")).isEqualTo(1);
    }
}
