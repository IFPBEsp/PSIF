package br.edu.ifpb.psif.shared.search;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import br.edu.ifpb.psif.shared.error.FieldValidationException;

/**
 * Testes unitários de {@link SearchTerm}.
 */
class SearchTermTest {

    @Test
    void shouldReturnEmptyWhenNullOrBlank() {
        assertTrue(SearchTerm.from(null).isEmpty());
        assertTrue(SearchTerm.from("   ").isEmpty());
    }

    @Test
    void shouldRejectSingleCharacterAfterTrim() {
        FieldValidationException exception = assertThrows(
                FieldValidationException.class, () -> SearchTerm.from(" a "));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        assertEquals("Digite pelo menos 2 caracteres para pesquisar.", exception.getFields().get("q"));
    }

    @Test
    void shouldTrimLowercaseAndEscapeLikeWildcards() {
        SearchTerm term = SearchTerm.from("  100%_A\\B  ").orElseThrow();

        assertEquals("100%_a\\b", term.normalized());
        assertEquals("%100\\%\\_a\\\\b%", term.toContainsPattern());
    }
}
