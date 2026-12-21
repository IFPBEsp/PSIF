package br.edu.ifpb.psif.students.domain;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Cálculo da idade do aluno em anos completos.
 */
public final class StudentAge {

    private StudentAge() {
    }

    /**
     * Conta os anos completos entre o nascimento e o dia informado.
     *
     * @param birthDate data de nascimento
     * @param today dia de referência
     * @return a idade em anos completos
     */
    public static int inYears(LocalDate birthDate, LocalDate today) {
        return Math.toIntExact(ChronoUnit.YEARS.between(birthDate, today));
    }
}
