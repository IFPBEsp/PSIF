package br.edu.ifpb.psif.courses.domain;

import java.util.Optional;
import java.util.UUID;

/**
 * Porta de domínio para consultar a maior série entre as turmas ativas de um curso (RN-03 e RN-04).
 */
public interface ActiveClassGradeQuery {

    /**
     * Retorna a maior série das turmas ativas vinculadas ao curso, ou vazio se não houver turma ativa.
     *
     * @param courseId identificador do curso
     * @return maior série ativa (1 a 4), ou vazio
     */
    Optional<Integer> findMaxActiveGradeByCourseId(UUID courseId);
}
