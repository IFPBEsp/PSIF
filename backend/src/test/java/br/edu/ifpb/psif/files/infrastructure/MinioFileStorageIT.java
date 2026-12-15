package br.edu.ifpb.psif.files.infrastructure;

import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

import io.minio.MinioClient;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.MinIOContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import br.edu.ifpb.psif.MinioTestContainers;
import br.edu.ifpb.psif.shared.error.ExternalIntegrationException;
import br.edu.ifpb.psif.shared.error.ResourceNotFoundException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes de integracao do storage com um MinIO real.
 */
@Testcontainers
class MinioFileStorageIT {

    @Container
    private static final MinIOContainer MINIO = MinioTestContainers.create();

    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n', 1, 2, 3};

    private MinioFileStorage storage;

    @BeforeEach
    void setUp() {
        StorageProperties properties = new StorageProperties(
                MINIO.getS3URL(), MINIO.getUserName(), MINIO.getPassword(), "bucket-" + UUID.randomUUID());
        storage = new MinioFileStorage(new StorageConfiguration().minioClient(properties), properties);
    }

    @Test
    void shouldCreateBucketAndReadBackStoredContent() throws IOException {
        storage.put("student_photo/1", PNG, "image/png");

        try (InputStream stream = storage.open("student_photo/1")) {
            assertThat(stream.readAllBytes()).isEqualTo(PNG);
        }
    }

    @Test
    void shouldAnswerMissingKeyAsNotFound() {
        storage.put("student_photo/1", PNG, "image/png");

        assertThatThrownBy(() -> storage.open("student_photo/inexistente"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void shouldDeleteContentAndIgnoreMissingKey() {
        storage.put("student_photo/1", PNG, "image/png");

        storage.delete("student_photo/1");

        assertThatThrownBy(() -> storage.open("student_photo/1")).isInstanceOf(ResourceNotFoundException.class);
        assertThatCode(() -> storage.delete("student_photo/1")).doesNotThrowAnyException();
    }

    @Test
    void shouldTranslateUnreachableStorageIntoIntegrationError() {
        StorageProperties offline = new StorageProperties("http://127.0.0.1:1", "usuario", "senha-secreta", "bucket");
        MinioClient client = new StorageConfiguration().minioClient(offline);
        MinioFileStorage unreachable = new MinioFileStorage(client, offline);

        assertThatThrownBy(() -> unreachable.put("chave", PNG, "image/png"))
                .isInstanceOf(ExternalIntegrationException.class);
    }
}
