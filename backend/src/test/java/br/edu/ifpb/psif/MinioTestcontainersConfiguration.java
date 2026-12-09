package br.edu.ifpb.psif;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistrar;
import org.testcontainers.containers.MinIOContainer;

/**
 * Configuração do Testcontainers para o MinIO usado pelos testes de integração de arquivos.
 */
@TestConfiguration(proxyBeanMethods = false)
public class MinioTestcontainersConfiguration {

    private static final String MINIO_IMAGE = "minio/minio:RELEASE.2023-09-04T19-57-37Z";

    /**
     * Provê o contêiner do MinIO.
     *
     * @return o contêiner do MinIO
     */
    @Bean
    public MinIOContainer minioContainer() {
        return new MinIOContainer(MINIO_IMAGE);
    }

    /**
     * Aponta as propriedades de storage para o contêiner.
     *
     * @param minio contêiner do MinIO
     * @return o registro das propriedades
     */
    @Bean
    public DynamicPropertyRegistrar storageProperties(MinIOContainer minio) {
        return registry -> {
            registry.add("psif.storage.endpoint", minio::getS3URL);
            registry.add("psif.storage.access-key", minio::getUserName);
            registry.add("psif.storage.secret-key", minio::getPassword);
            registry.add("psif.storage.bucket", () -> "psif-files-test");
        };
    }
}
