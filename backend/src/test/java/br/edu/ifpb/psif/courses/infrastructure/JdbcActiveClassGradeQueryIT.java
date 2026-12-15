package br.edu.ifpb.psif.courses.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifpb.psif.DatabaseTestSupport;
import br.edu.ifpb.psif.TestcontainersConfiguration;

/**
 * Testes de integração da consulta da maior série ativa do curso na tabela {@code school_classes}.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
@ActiveProfiles("production")
class JdbcActiveClassGradeQueryIT {

    @Autowired
    private JdbcActiveClassGradeQuery query;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldReturnHighestGradeAmongActiveClassesIgnoringInactiveOnes() {
        UUID courseId = DatabaseTestSupport.insertCourse(jdbcTemplate, "TIN", "Técnico em Informática", 4);
        DatabaseTestSupport.insertClass(jdbcTemplate, courseId, 2, 2026);
        DatabaseTestSupport.insertClass(jdbcTemplate, courseId, 3, 2026);
        jdbcTemplate.update(
                "INSERT INTO school_classes (course_id, grade, school_year, status) VALUES (?, 4, 2025, 'INACTIVE')",
                courseId);

        assertThat(query.findMaxActiveGradeByCourseId(courseId)).contains(3);
    }

    @Test
    void shouldReturnEmptyWhenCourseHasOnlyInactiveClasses() {
        UUID courseId = DatabaseTestSupport.insertCourse(jdbcTemplate, "TAD", "Técnico em Administração", 3);
        jdbcTemplate.update(
                "INSERT INTO school_classes (course_id, grade, school_year, status) VALUES (?, 3, 2025, 'INACTIVE')",
                courseId);

        assertThat(query.findMaxActiveGradeByCourseId(courseId)).isEmpty();
    }
}
