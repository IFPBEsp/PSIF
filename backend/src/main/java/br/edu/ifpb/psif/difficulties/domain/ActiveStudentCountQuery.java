package br.edu.ifpb.psif.difficulties.domain;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;

/**
 * Consulta a quantidade de alunos ativos vinculados a dificuldades (RN-09).
 */
public interface ActiveStudentCountQuery {

    /**
     * Conta alunos ativos vinculados para cada dificuldade informada.
     *
     * @param difficultyIds identificadores das dificuldades
     * @return mapa do identificador da dificuldade para a quantidade de alunos ativos vinculados
     */
    Map<UUID, Long> countActiveStudentsByDifficultyIds(Collection<UUID> difficultyIds);

    /**
     * Conta alunos ativos vinculados a uma dificuldade.
     *
     * @param difficultyId identificador da dificuldade
     * @return quantidade de alunos ativos vinculados
     */
    long countActiveStudentsByDifficultyId(UUID difficultyId);
}
