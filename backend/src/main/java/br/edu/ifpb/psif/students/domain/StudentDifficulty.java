package br.edu.ifpb.psif.students.domain;

import java.util.UUID;

/**
 * Dificuldade do aluno com a descrição do catálogo.
 *
 * @param id identificador da dificuldade
 * @param name nome da dificuldade
 * @param description descrição da dificuldade
 */
public record StudentDifficulty(UUID id, String name, String description) {
}
