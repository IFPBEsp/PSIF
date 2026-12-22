package br.edu.ifpb.psif.difficulties.application;

import br.edu.ifpb.psif.difficulties.domain.Difficulty;

/**
 * Dificuldade carregada com a quantidade de alunos ativos vinculados (RN-09).
 *
 * @param difficulty entidade de domínio com os autores carregados
 * @param activeStudentCount quantidade de alunos ativos vinculados
 */
public record DifficultyView(Difficulty difficulty, long activeStudentCount) {
}
