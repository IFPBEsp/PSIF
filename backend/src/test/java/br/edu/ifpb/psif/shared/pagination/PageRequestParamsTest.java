package br.edu.ifpb.psif.shared.pagination;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;

import br.edu.ifpb.psif.shared.error.FieldValidationException;

/**
 * Testes unitários de {@link PageRequestParams} e {@link PageResponse}.
 */
class PageRequestParamsTest {

    private static final Map<String, String> ALLOWED = Map.of("code", "code");
    private static final Sort.Order DEFAULT_ORDER = Sort.Order.asc("code");

    @Test
    void shouldApplyDefaultsAndTieBreakerOrder() {
        Pageable pageable = PageRequestParams.of(null, null, null, ALLOWED, DEFAULT_ORDER);

        assertEquals(0, pageable.getPageNumber());
        assertEquals(20, pageable.getPageSize());
        assertEquals(Sort.Order.asc("code"), pageable.getSort().getOrderFor("code"));
        assertEquals(Sort.Order.asc("id"), pageable.getSort().getOrderFor("id"));
    }

    @Test
    void shouldMapSpringPageToPageResponseWithExpectedTotals() {
        PageRequest request = PageRequest.of(0, 20);
        PageImpl<String> springPage = new PageImpl<>(List.of("A", "B"), request, 45);

        PageResponse<String> response = PageResponse.from(springPage);

        assertEquals(0, response.page());
        assertEquals(20, response.size());
        assertEquals(45, response.totalElements());
        assertEquals(3, response.totalPages());
    }

    @Test
    void shouldRejectNegativePage() {
        FieldValidationException exception = assertThrows(
                FieldValidationException.class,
                () -> PageRequestParams.of(-1, 20, null, ALLOWED, DEFAULT_ORDER));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        assertTrue(exception.getFields().containsKey("page"));
    }

    @Test
    void shouldRejectSizeOutsideRange() {
        FieldValidationException zero = assertThrows(
                FieldValidationException.class,
                () -> PageRequestParams.of(0, 0, null, ALLOWED, DEFAULT_ORDER));
        FieldValidationException aboveMax = assertThrows(
                FieldValidationException.class,
                () -> PageRequestParams.of(0, 101, null, ALLOWED, DEFAULT_ORDER));

        assertTrue(zero.getFields().containsKey("size"));
        assertTrue(aboveMax.getFields().containsKey("size"));
    }

    @Test
    void shouldRejectDisallowedFieldOrInvalidDirectionInSort() {
        FieldValidationException badField = assertThrows(
                FieldValidationException.class,
                () -> PageRequestParams.of(0, 20, "name,asc", ALLOWED, DEFAULT_ORDER));
        FieldValidationException badDirection = assertThrows(
                FieldValidationException.class,
                () -> PageRequestParams.of(0, 20, "code,up", ALLOWED, DEFAULT_ORDER));
        FieldValidationException badFormat = assertThrows(
                FieldValidationException.class,
                () -> PageRequestParams.of(0, 20, "code", ALLOWED, DEFAULT_ORDER));

        assertTrue(badField.getFields().containsKey("sort"));
        assertTrue(badDirection.getFields().containsKey("sort"));
        assertTrue(badFormat.getFields().containsKey("sort"));
    }

    @Test
    void shouldRejectDirectionNotAllowedForTheCadastro() {
        FieldValidationException descending = assertThrows(
                FieldValidationException.class,
                () -> PageRequestParams.of(
                        0, 20, "code,desc", ALLOWED, java.util.EnumSet.of(Sort.Direction.ASC), DEFAULT_ORDER));

        assertTrue(descending.getFields().containsKey("sort"));
        assertEquals("Direção de ordenação não permitida. Use asc.", descending.getFields().get("sort"));

        Pageable ascending = PageRequestParams.of(
                0, 20, "code,asc", ALLOWED, java.util.EnumSet.of(Sort.Direction.ASC), DEFAULT_ORDER);
        assertEquals(Sort.Order.asc("code"), ascending.getSort().getOrderFor("code"));
    }
}
