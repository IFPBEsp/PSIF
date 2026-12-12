package br.edu.ifpb.psif.files.application;

import java.io.InputStream;

/**
 * Conteúdo de um arquivo pronto para ser servido.
 *
 * @param name nome original
 * @param contentType tipo do conteúdo
 * @param sizeBytes tamanho em bytes
 * @param stream fluxo do conteúdo, que o chamador fecha
 */
public record FileContent(String name, String contentType, long sizeBytes, InputStream stream) {
}
