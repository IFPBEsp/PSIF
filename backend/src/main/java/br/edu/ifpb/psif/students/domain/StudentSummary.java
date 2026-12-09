package br.edu.ifpb.psif.students.domain;

import java.util.UUID;

/**
 * Resumo de um aluno exibido em listagens e na abertura do cadastro.
 *
 * @param id identificador do aluno
 * @param name nome do usuário do aluno
 * @param email e-mail do usuário do aluno
 * @param status situação do aluno
 */
public record StudentSummary(UUID id, String name, String email, String status) {
}
