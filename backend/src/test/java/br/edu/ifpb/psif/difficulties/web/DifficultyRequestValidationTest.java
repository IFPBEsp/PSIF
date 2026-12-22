package br.edu.ifpb.psif.difficulties.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

import org.junit.jupiter.api.Test;

import br.edu.ifpb.psif.difficulties.application.SaveDifficultyCommand;
import br.edu.ifpb.psif.difficulties.domain.DifficultyType;
import br.edu.ifpb.psif.shared.error.FieldValidationException;

class DifficultyRequestValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void shouldAcceptValidRequestWithoutOptionalFields() {
        DifficultyRequest request = new DifficultyRequest(
                "Dislexia",
                "LEARNING_DIFFICULTY",
                "Dificuldade persistente na leitura e na escrita.",
                null,
                "   ");

        assertThat(validator.validate(request)).isEmpty();

        SaveDifficultyCommand command = request.toCommand();
        assertThat(command.type()).isEqualTo(DifficultyType.LEARNING_DIFFICULTY);
        assertThat(command.characteristics()).isNull();
        assertThat(command.moreInfo()).isNull();
    }

    @Test
    void shouldRejectBlankRequiredFieldsWithPrdMessages() {
        DifficultyRequest request = new DifficultyRequest("   ", "   ", "   ", null, null);

        Map<String, String> errors = violationsByField(validator.validate(request));

        assertThat(errors).containsEntry("name", "Preencha o campo Nome para salvar a dificuldade.");
        assertThat(errors).containsEntry("type", "Preencha o campo Tipo para salvar a dificuldade.");
        assertThat(errors).containsEntry("description", "Preencha o campo O que é para salvar a dificuldade.");
    }

    @Test
    void shouldRejectNameAndDescriptionExceedingMaxLength() {
        DifficultyRequest request = new DifficultyRequest(
                "A".repeat(151),
                "OTHER",
                "B".repeat(301),
                null,
                null);

        Map<String, String> errors = violationsByField(validator.validate(request));

        assertThat(errors).containsEntry(
                "name", "O nome pode ter até 150 caracteres. Reduza o nome e salve de novo.");
        assertThat(errors).containsEntry(
                "description", "O campo O que é pode ter até 300 caracteres. Reduza o texto e salve de novo.");
    }

    @Test
    void shouldLimitOptionalTextsToTwoThousandCharacters() {
        DifficultyRequest atLimit = new DifficultyRequest(
                "Dislexia", "OTHER", "Descrição válida.", "C".repeat(2000), "M".repeat(2000));
        DifficultyRequest overLimit = new DifficultyRequest(
                "Dislexia", "OTHER", "Descrição válida.", "C".repeat(2001), "M".repeat(2001));

        assertThat(validator.validate(atLimit)).isEmpty();
        assertThat(violationsByField(validator.validate(overLimit))).containsOnly(
                Map.entry("characteristics",
                        "O campo Características pode ter até 2000 caracteres. Reduza o texto e salve de novo."),
                Map.entry("moreInfo",
                        "O campo Mais informações pode ter até 2000 caracteres. Reduza o texto e salve de novo."));
    }

    @Test
    void shouldRejectInvalidTypeOnConversion() {
        DifficultyRequest request = new DifficultyRequest(
                "Dislexia",
                "INVALID_TYPE",
                "Descrição válida.",
                null,
                null);

        assertThatThrownBy(request::toCommand)
                .isInstanceOf(FieldValidationException.class)
                .satisfies(ex -> {
                    FieldValidationException fieldEx = (FieldValidationException) ex;
                    assertThat(fieldEx.getFields()).containsKey("type");
                });
    }

    private static Map<String, String> violationsByField(Set<ConstraintViolation<DifficultyRequest>> violations) {
        return violations.stream().collect(Collectors.toMap(
                v -> v.getPropertyPath().toString(),
                ConstraintViolation::getMessage));
    }
}
