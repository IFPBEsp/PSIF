package br.edu.ifpb.psif.students.domain;

import java.time.Instant;

/**
 * Vínculo encerrado do aluno com um responsável.
 *
 * @param guardian responsável
 * @param linkedAt início do vínculo
 * @param unlinkedAt fim do vínculo
 */
public record GuardianPeriod(StudentGuardian guardian, Instant linkedAt, Instant unlinkedAt) {
}
