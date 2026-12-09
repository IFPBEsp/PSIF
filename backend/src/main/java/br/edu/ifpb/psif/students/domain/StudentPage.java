package br.edu.ifpb.psif.students.domain;

import java.util.List;

/**
 * Página de alunos já restrita ao escopo do perfil.
 *
 * @param items alunos da página
 * @param total quantidade total de alunos no escopo
 */
public record StudentPage(List<StudentSummary> items, long total) {
}
