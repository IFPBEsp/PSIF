package br.edu.ifpb.psif.files.web;

import java.time.Instant;
import java.util.UUID;

import br.edu.ifpb.psif.files.application.FileView;

/**
 * Dados de um arquivo, sem endereço nem chave do storage.
 *
 * @param id id do arquivo
 * @param name nome original
 * @param contentType tipo do conteúdo
 * @param sizeBytes tamanho em bytes
 * @param uploadedAt instante do envio
 * @param uploadedByName nome de quem enviou
 */
public record FileResponse(
        UUID id, String name, String contentType, long sizeBytes, Instant uploadedAt, String uploadedByName) {

    static FileResponse from(FileView view) {
        return new FileResponse(
                view.id(), view.name(), view.contentType(), view.sizeBytes(), view.uploadedAt(), view.uploadedByName());
    }
}
