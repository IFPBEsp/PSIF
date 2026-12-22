package br.edu.ifpb.psif.students.domain;

import java.time.LocalDate;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes unitários do cálculo da idade do aluno.
 */
class StudentAgeTest {

    @ParameterizedTest
    @CsvSource({
        "2010-03-10, 2026-03-09, 15",
        "2010-03-10, 2026-03-10, 16",
        "2008-02-29, 2026-02-28, 17",
        "2008-02-29, 2026-03-01, 18"
    })
    void shouldCountCompletedYears(LocalDate birthDate, LocalDate today, int expected) {
        assertThat(StudentAge.inYears(birthDate, today)).isEqualTo(expected);
    }
}
