package br.edu.ifpb.psif.users.application;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

import br.edu.ifpb.psif.auth.application.PasswordPolicy;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes unitarios da geracao de senha provisoria.
 */
class ProvisionalPasswordGeneratorTest {

    @Test
    void shouldGenerateTwelveCharactersWithLettersAndDigits() {
        String password = ProvisionalPasswordGenerator.generate();

        assertThat(password).hasSize(ProvisionalPasswordGenerator.LENGTH);
        assertThat(password).containsPattern("[A-Za-z]");
        assertThat(password).containsPattern("[0-9]");
        assertThat(PasswordPolicy.isValid(password)).isTrue();
    }

    @Test
    void shouldNotUseAmbiguousCharacters() {
        for (int attempt = 0; attempt < 200; attempt++) {
            String password = ProvisionalPasswordGenerator.generate();

            assertThat(password).doesNotContain("O", "0", "l", "1");
            assertThat(password).matches("[A-Za-z2-9]{" + ProvisionalPasswordGenerator.LENGTH + "}");
        }
    }

    @Test
    void shouldProduceDifferentPasswords() {
        Set<String> generated = new HashSet<>();

        for (int attempt = 0; attempt < 100; attempt++) {
            generated.add(ProvisionalPasswordGenerator.generate());
        }

        assertThat(generated).hasSizeGreaterThan(95);
    }
}
