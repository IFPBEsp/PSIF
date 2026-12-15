package br.edu.ifpb.psif.courses.infrastructure;

import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import br.edu.ifpb.psif.courses.domain.ActiveClassGradeQuery;

/**
 * Implementação JDBC da consulta de maior série ativa diretamente na tabela {@code school_classes}.
 */
@Component
public class JdbcActiveClassGradeQuery implements ActiveClassGradeQuery {

    private static final String SQL = """
            SELECT MAX(grade)
            FROM school_classes
            WHERE course_id = ?
              AND status = 'ACTIVE'
            """;

    private final JdbcTemplate jdbcTemplate;

    public JdbcActiveClassGradeQuery(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<Integer> findMaxActiveGradeByCourseId(UUID courseId) {
        Integer maxGrade = jdbcTemplate.queryForObject(SQL, Integer.class, courseId);
        return Optional.ofNullable(maxGrade);
    }
}
