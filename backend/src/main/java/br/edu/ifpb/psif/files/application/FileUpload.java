package br.edu.ifpb.psif.files.application;

/**
 * Arquivo recebido para envio.
 *
 * @param originalName nome informado pelo navegador
 * @param content conteúdo completo
 */
public record FileUpload(String originalName, byte[] content) {
}
