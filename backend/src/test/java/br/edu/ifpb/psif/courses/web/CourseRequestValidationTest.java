package br.edu.ifpb.psif.courses.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

import org.junit.jupiter.api.Test;

class CourseRequestValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void shouldAcceptValidRequest() {
        CourseRequest request = new CourseRequest("TIN", "Técnico em Informática", 4);

        assertThat(validator.validate(request)).isEmpty();
    }

    @Test
    void shouldRejectBlankFieldsWithPrdMessages() {
        CourseRequest request = new CourseRequest("   ", "   ", null);

        Map<String, String> errors = violationsByField(validator.validate(request));

        assertThat(errors).containsEntry("code", "Preencha o campo Sigla para salvar o curso.");
        assertThat(errors).containsEntry("name", "Preencha o campo Nome para salvar o curso.");
        assertThat(errors).containsEntry("seriesCount", "Preencha o campo Número de séries para salvar o curso.");
    }

    @Test
    void shouldRejectCodeAndNameExceedingMaxLength() {
        CourseRequest request = new CourseRequest("A".repeat(11), "B".repeat(151), 3);

        Map<String, String> errors = violationsByField(validator.validate(request));

        assertThat(errors).containsEntry(
                "code", "A sigla pode ter até 10 caracteres. Reduza a sigla e salve de novo.");
        assertThat(errors).containsEntry(
                "name", "O nome pode ter até 150 caracteres. Reduza o nome e salve de novo.");
    }

    @Test
    void shouldRejectSeriesCountOutsideBounds() {
        Map<String, String> below = violationsByField(
                validator.validate(new CourseRequest("TIN", "Informática", 0)));
        Map<String, String> above = violationsByField(
                validator.validate(new CourseRequest("TIN", "Informática", 5)));

        assertThat(below).containsEntry(
                "seriesCount", "O número de séries deve ser de 1 a 4. Corrija e salve de novo.");
        assertThat(above).containsEntry(
                "seriesCount", "O número de séries deve ser de 1 a 4. Corrija e salve de novo.");
    }

    private static Map<String, String> violationsByField(Set<ConstraintViolation<CourseRequest>> violations) {
        return violations.stream().collect(Collectors.toMap(
                v -> v.getPropertyPath().toString(),
                ConstraintViolation::getMessage));
    }
}
