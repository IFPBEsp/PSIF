package br.edu.ifpb.psif.auth.application;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import br.edu.ifpb.psif.shared.error.BusinessRuleException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes da regra de senha do cadastro.
 */
class PasswordPolicyTest {

    @ParameterizedTest
    @ValueSource(strings = {"Senha123", "abc12345", "1a2b3c4d", "SenhaLonga2026"})
    void shouldAcceptPasswordWithLettersAndDigits(String password) {
        assertThat(PasswordPolicy.isValid(password)).isTrue();
        assertThatCode(() -> PasswordPolicy.validate(password)).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @ValueSource(strings = {"Senha12", "senhasemnumero", "12345678", "", "        "})
    void shouldRejectPasswordOutsideRule(String password) {
        assertThat(PasswordPolicy.isValid(password)).isFalse();
        assertThatThrownBy(() -> PasswordPolicy.validate(password))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("8 caracteres");
    }

    @Test
    void shouldRejectNullPassword() {
        assertThat(PasswordPolicy.isValid(null)).isFalse();
    }

    @Test
    void shouldAcceptPasswordAtTheBcryptByteLimit() {
        String password = "a1" + "x".repeat(72 - 2);

        assertThat(password).hasSize(72);
        assertThat(PasswordPolicy.isValid(password)).isTrue();
        assertThatCode(() -> PasswordPolicy.validate(password)).doesNotThrowAnyException();
    }

    @Test
    void shouldRejectPasswordAboveTheBcryptByteLimit() {
        String password = "a1" + "x".repeat(72 - 1);

        assertThat(PasswordPolicy.isValid(password)).isFalse();
        assertThatThrownBy(() -> PasswordPolicy.validate(password))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("72");
    }

    @Test
    void shouldCountUtf8BytesInsteadOfCharacters() {
        String password = "á1" + "á".repeat(35);

        assertThat(password).hasSizeLessThanOrEqualTo(72);
        assertThat(PasswordPolicy.isValid(password)).isFalse();
        assertThatThrownBy(() -> PasswordPolicy.validate(password))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("72");
    }
}
