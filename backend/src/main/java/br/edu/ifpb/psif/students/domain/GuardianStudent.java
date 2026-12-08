package br.edu.ifpb.psif.students.domain;

import java.util.UUID;

/**
 * Aluno vinculado ao responsável, com a turma atual quando houver.
 *
 * @param id identificador do aluno
 * @param name nome do aluno
 * @param className turma atual no formato "2º TIN 2026", ou nulo quando o aluno não tem matrícula aberta
 */
public record GuardianStudent(UUID id, String name, String className) {
}
