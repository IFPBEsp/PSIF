package br.edu.ifpb.psif.students.domain;

import java.time.Instant;

/**
 * Período encerrado do aluno em uma turma.
 *
 * @param schoolClass turma
 * @param startedAt início na turma
 * @param endedAt saída da turma
 */
public record ClassPeriod(StudentClass schoolClass, Instant startedAt, Instant endedAt) {
}
