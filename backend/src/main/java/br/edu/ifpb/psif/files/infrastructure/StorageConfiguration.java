package br.edu.ifpb.psif.files.infrastructure;

import io.minio.MinioClient;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configura o cliente do MinIO usado pelo storage de arquivos.
 */
@Configuration
@EnableConfigurationProperties(StorageProperties.class)
public class StorageConfiguration {

    private static final Logger log = LoggerFactory.getLogger(StorageConfiguration.class);

    /**
     * Cria o cliente do MinIO sem abrir conexão; a primeira chamada ao storage é que conecta.
     * <p>
     * Sem credenciais, a aplicação sobe e o storage responde com falha de integração quando for
     * usado.
     *
     * @param properties conexão com o storage
     * @return o cliente do MinIO
     */
    @Bean
    public MinioClient minioClient(StorageProperties properties) {
        MinioClient.Builder builder = MinioClient.builder().endpoint(properties.endpoint());

        if (isBlank(properties.accessKey()) || isBlank(properties.secretKey())) {
            log.warn("STORAGE_ACCESS_KEY ou STORAGE_SECRET_KEY não configuradas; o envio de arquivos vai falhar.");
            return builder.build();
        }

        return builder.credentials(properties.accessKey(), properties.secretKey()).build();
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
