package br.edu.ifpb.psif.files.application;

import java.time.Instant;
import java.util.UUID;

/**
 * Dados de um arquivo para quem vê o registro dono, sem endereço nem chave do storage.
 *
 * @param id id do arquivo
 * @param name nome original
 * @param contentType tipo do conteúdo
 * @param sizeBytes tamanho em bytes
 * @param uploadedAt instante do envio
 * @param uploadedByName nome de quem enviou
 */
public record FileView(
        UUID id, String name, String contentType, long sizeBytes, Instant uploadedAt, String uploadedByName) {
}
