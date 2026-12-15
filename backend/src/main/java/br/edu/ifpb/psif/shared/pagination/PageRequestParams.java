package br.edu.ifpb.psif.shared.pagination;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import br.edu.ifpb.psif.shared.error.FieldValidationException;

/**
 * Converte os parâmetros {@code page}, {@code size} e {@code sort} de uma listagem em {@link Pageable}.
 * <p>
 * Cada cadastro informa os campos de ordenação liberados e, quando precisa, as direções permitidas. Valores
 * inválidos viram {@link FieldValidationException} com o campo afetado.
 */
public final class PageRequestParams {

    /**
     * Quantidade de itens por página quando o parâmetro não é informado (RG-19).
     */
    public static final int DEFAULT_SIZE = 20;

    /**
     * Maior quantidade de itens por página aceita.
     */
    public static final int MAX_SIZE = 100;

    private static final String PAGE_FIELD = "page";
    private static final String SIZE_FIELD = "size";
    private static final String SORT_FIELD = "sort";
    private static final String TIE_BREAKER_PROPERTY = "id";
    private static final Set<Sort.Direction> ANY_DIRECTION = EnumSet.allOf(Sort.Direction.class);

    private PageRequestParams() {
    }

    /**
     * Monta o {@link Pageable} aceitando qualquer direção de ordenação.
     *
     * @param page número da página, a partir de 0; nulo usa 0
     * @param size itens por página, de 1 a {@link #MAX_SIZE}; nulo usa {@link #DEFAULT_SIZE}
     * @param sort ordenação no formato {@code campo,direção}; nulo ou vazio usa a ordenação padrão
     * @param allowedSortFields campos liberados, do nome na API para a propriedade da entidade
     * @param defaultOrder ordenação padrão
     * @return paginação com a ordenação pedida e desempate estável por id
     * @throws FieldValidationException quando algum parâmetro é inválido
     */
    public static Pageable of(
            Integer page,
            Integer size,
            String sort,
            Map<String, String> allowedSortFields,
            Sort.Order defaultOrder) {
        return of(page, size, sort, allowedSortFields, ANY_DIRECTION, defaultOrder);
    }

    /**
     * Monta o {@link Pageable} restringindo as direções de ordenação aceitas.
     *
     * @param page número da página, a partir de 0; nulo usa 0
     * @param size itens por página, de 1 a {@link #MAX_SIZE}; nulo usa {@link #DEFAULT_SIZE}
     * @param sort ordenação no formato {@code campo,direção}; nulo ou vazio usa a ordenação padrão
     * @param allowedSortFields campos liberados, do nome na API para a propriedade da entidade
     * @param allowedDirections direções que o cadastro aceita
     * @param defaultOrder ordenação padrão
     * @return paginação com a ordenação pedida e desempate estável por id
     * @throws FieldValidationException quando algum parâmetro é inválido
     */
    public static Pageable of(
            Integer page,
            Integer size,
            String sort,
            Map<String, String> allowedSortFields,
            Set<Sort.Direction> allowedDirections,
            Sort.Order defaultOrder) {

        int resolvedPage = page == null ? 0 : page;
        if (resolvedPage < 0) {
            throw new FieldValidationException(PAGE_FIELD, "O número da página deve ser maior ou igual a 0.");
        }

        int resolvedSize = size == null ? DEFAULT_SIZE : size;
        if (resolvedSize < 1 || resolvedSize > MAX_SIZE) {
            throw new FieldValidationException(SIZE_FIELD, "O tamanho da página deve ser entre 1 e 100.");
        }

        Sort.Order primaryOrder = resolveOrder(sort, allowedSortFields, allowedDirections, defaultOrder);
        List<Sort.Order> orders = new ArrayList<>();
        orders.add(primaryOrder);
        if (!TIE_BREAKER_PROPERTY.equals(primaryOrder.getProperty())) {
            orders.add(Sort.Order.asc(TIE_BREAKER_PROPERTY));
        }

        return PageRequest.of(resolvedPage, resolvedSize, Sort.by(orders));
    }

    private static Sort.Order resolveOrder(
            String rawSort,
            Map<String, String> allowedSortFields,
            Set<Sort.Direction> allowedDirections,
            Sort.Order defaultOrder) {

        if (rawSort == null || rawSort.isBlank()) {
            return defaultOrder;
        }

        String[] parts = rawSort.trim().split(",");
        if (parts.length != 2 || parts[0].isBlank() || parts[1].isBlank()) {
            throw new FieldValidationException(
                    SORT_FIELD, "Informe a ordenação no formato campo,direção (asc ou desc).");
        }

        String apiField = parts[0].trim();
        String entityProperty = allowedSortFields.get(apiField);
        if (entityProperty == null) {
            throw new FieldValidationException(
                    SORT_FIELD, "Campo de ordenação não permitido: " + apiField + ".");
        }

        String rawDirection = parts[1].trim().toLowerCase(Locale.ROOT);
        Sort.Direction direction = switch (rawDirection) {
            case "asc" -> Sort.Direction.ASC;
            case "desc" -> Sort.Direction.DESC;
            default -> throw new FieldValidationException(
                    SORT_FIELD, "Direção de ordenação inválida. Use " + directionOptions(allowedDirections) + ".");
        };

        if (!allowedDirections.contains(direction)) {
            throw new FieldValidationException(
                    SORT_FIELD, "Direção de ordenação não permitida. Use " + directionOptions(allowedDirections) + ".");
        }

        return new Sort.Order(direction, entityProperty);
    }

    private static String directionOptions(Set<Sort.Direction> allowedDirections) {
        return EnumSet.copyOf(allowedDirections).stream()
                .map(direction -> direction.name().toLowerCase(Locale.ROOT))
                .collect(Collectors.joining(" ou "));
    }
}
