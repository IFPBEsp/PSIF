package br.edu.ifpb.psif.files.application;

import java.io.InputStream;

/**
 * Porta do storage de conteúdo dos arquivos.
 * <p>
 * Falhas de comunicação viram {@link br.edu.ifpb.psif.shared.error.ExternalIntegrationException}.
 */
public interface FileStorage {

    /**
     * Grava o conteúdo na chave informada.
     *
     * @param key chave gerada pelo backend
     * @param content conteúdo completo
     * @param contentType tipo do conteúdo
     */
    void put(String key, byte[] content, String contentType);

    /**
     * Abre o conteúdo de uma chave para leitura.
     *
     * @param key chave do conteúdo
     * @return o fluxo do conteúdo, que o chamador fecha
     * @throws br.edu.ifpb.psif.shared.error.ResourceNotFoundException quando a chave não existe
     */
    InputStream open(String key);

    /**
     * Apaga o conteúdo de uma chave; chave inexistente não é erro.
     *
     * @param key chave do conteúdo
     */
    void delete(String key);
}
