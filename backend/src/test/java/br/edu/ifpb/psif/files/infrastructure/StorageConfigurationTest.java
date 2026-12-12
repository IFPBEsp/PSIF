package br.edu.ifpb.psif.files.infrastructure;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes unitarios da criacao do cliente do storage.
 */
class StorageConfigurationTest {

    @Test
    void shouldCreateClientWithoutCredentialsSoTheApplicationStarts() {
        StorageProperties properties = new StorageProperties("http://minio:9000", "", null, "psif-files");

        assertThat(new StorageConfiguration().minioClient(properties)).isNotNull();
    }

    @Test
    void shouldCreateClientWithCredentials() {
        StorageProperties properties = new StorageProperties("http://minio:9000", "usuario", "senha-secreta", "psif-files");

        assertThat(new StorageConfiguration().minioClient(properties)).isNotNull();
    }
}
