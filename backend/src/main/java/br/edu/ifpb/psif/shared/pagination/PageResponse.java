package br.edu.ifpb.psif.shared.pagination;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Página de resultados de uma listagem, no formato que o frontend consome.
 *
 * @param content itens da página
 * @param page número da página, a partir de 0
 * @param size quantidade de itens por página
 * @param totalElements total de itens encontrados em todas as páginas
 * @param totalPages total de páginas
 * @param <T> tipo dos itens da página
 */
@Schema(description = "Página de resultados de uma listagem")
public record PageResponse<T>(
        @Schema(description = "Itens da página") List<T> content,
        @Schema(description = "Número da página, a partir de 0", example = "0") int page,
        @Schema(description = "Quantidade de itens por página", example = "20") int size,
        @Schema(description = "Total de itens encontrados", example = "45") long totalElements,
        @Schema(description = "Total de páginas", example = "3") int totalPages) {
}
