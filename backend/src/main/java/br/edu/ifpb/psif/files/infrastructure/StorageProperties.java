package br.edu.ifpb.psif.files.infrastructure;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Conexão do backend com o storage de arquivos, lida das variáveis {@code STORAGE_*}.
 *
 * @param endpoint endereço interno do storage
 * @param accessKey chave de acesso
 * @param secretKey segredo da chave de acesso
 * @param bucket bucket privado dos arquivos
 */
@ConfigurationProperties(prefix = "psif.storage")
public record StorageProperties(String endpoint, String accessKey, String secretKey, String bucket) {
}
