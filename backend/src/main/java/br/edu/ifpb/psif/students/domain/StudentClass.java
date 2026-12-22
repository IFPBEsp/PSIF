package br.edu.ifpb.psif.students.domain;

/**
 * Turma do aluno com o curso.
 *
 * @param courseCode sigla do curso
 * @param courseName nome do curso
 * @param grade série
 * @param schoolYear ano letivo
 */
public record StudentClass(String courseCode, String courseName, int grade, int schoolYear) {
}
