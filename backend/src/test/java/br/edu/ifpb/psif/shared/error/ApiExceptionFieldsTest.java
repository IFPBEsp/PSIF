package br.edu.ifpb.psif.shared.error;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

/**
 * Testes unitários da serialização de {@code fields} em {@link ApiException}.
 */
class ApiExceptionFieldsTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    @SuppressWarnings("unchecked")
    void shouldIncludeFieldsPropertyWhenConflictHasField() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/courses");
        ConflictException exception = new ConflictException("code", "Já existe um curso com esta sigla.");

        ResponseEntity<ProblemDetail> response = handler.handleApiException(exception, request);

        assertEquals(409, response.getStatusCode().value());
        Map<String, String> fields = (Map<String, String>) response.getBody().getProperties().get("fields");
        assertEquals("Já existe um curso com esta sigla.", fields.get("code"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void shouldIncludeFieldsPropertyWhenBusinessRuleHasField() {
        MockHttpServletRequest request = new MockHttpServletRequest("PUT", "/courses/1");
        BusinessRuleException exception = new BusinessRuleException("seriesCount", "Série inválida.");

        ResponseEntity<ProblemDetail> response = handler.handleApiException(exception, request);

        assertEquals(422, response.getStatusCode().value());
        Map<String, String> fields = (Map<String, String>) response.getBody().getProperties().get("fields");
        assertEquals("Série inválida.", fields.get("seriesCount"));
    }

    @Test
    void shouldOmitFieldsPropertyWhenBusinessRuleHasNoField() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/courses/1/inactivate");
        BusinessRuleException exception = new BusinessRuleException("Este curso tem turmas ativas.");

        ResponseEntity<ProblemDetail> response = handler.handleApiException(exception, request);

        assertEquals(422, response.getStatusCode().value());
        assertNull(response.getBody().getProperties());
    }
}
