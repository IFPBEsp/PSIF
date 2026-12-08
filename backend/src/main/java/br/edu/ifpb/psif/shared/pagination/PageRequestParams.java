package br.edu.ifpb.psif.shared.pagination;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import br.edu.ifpb.psif.shared.error.FieldValidationException;

/**
 * Valida e converte os parâmetros de paginação e ordenação da listagem (RG-19).
 */
public final class PageRequestParams {

    /**
     * Tamanho padrão de página adotado nas listagens.
     */
    public static final int DEFAULT_SIZE = 20;

    /**
     * Tamanho máximo permitido por página.
     */
    public static final int MAX_SIZE = 100;

    private static final String PAGE_FIELD = "page";
    private static final String SIZE_FIELD = "size";
    private static final String SORT_FIELD = "sort";
    private static final String TIE_BREAKER_PROPERTY = "id";

    private PageRequestParams() {
    }

    /**
     * Valida {@code page}, {@code size} e {@code sort} e devolve um {@link Pageable} com ordenação estável.
     *
     * @param page número da página, começando em 0 (nulo assume 0)
     * @param size quantidade de itens por página, de 1 a 100 (nulo assume 20)
     * @param sort expressão no formato {@code campo,direção} (nulo ou vazio usa {@code defaultOrder})
     * @param allowedSortFields mapa de campo da API para propriedade da entidade permitidos na ordenação
     * @param defaultOrder ordenação padrão aplicada quando {@code sort} não é informado
     * @return {@link Pageable} pronto para consulta
     * @throws FieldValidationException quando algum parâmetro é inválido
     */
    public static Pageable of(
            Integer page,
            Integer size,
            String sort,
            Map<String, String> allowedSortFields,
            Sort.Order defaultOrder) {

        int resolvedPage = page == null ? 0 : page;
        if (resolvedPage < 0) {
            throw new FieldValidationException(PAGE_FIELD, "O número da página deve ser maior ou igual a 0.");
        }

        int resolvedSize = size == null ? DEFAULT_SIZE : size;
        if (resolvedSize < 1 || resolvedSize > MAX_SIZE) {
            throw new FieldValidationException(SIZE_FIELD, "O tamanho da página deve ser entre 1 e 100.");
        }

        Sort.Order primaryOrder = resolveOrder(sort, allowedSortFields, defaultOrder);
        List<Sort.Order> orders = new ArrayList<>();
        orders.add(primaryOrder);
        if (!TIE_BREAKER_PROPERTY.equals(primaryOrder.getProperty())) {
            orders.add(Sort.Order.asc(TIE_BREAKER_PROPERTY));
        }

        return PageRequest.of(resolvedPage, resolvedSize, Sort.by(orders));
    }

    private static Sort.Order resolveOrder(
            String rawSort, Map<String, String> allowedSortFields, Sort.Order defaultOrder) {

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
                    SORT_FIELD, "Direção de ordenação inválida. Use asc ou desc.");
        };

        return new Sort.Order(direction, entityProperty);
    }
}
