package br.edu.ifpb.psif.files.infrastructure;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.errors.ErrorResponseException;
import io.minio.errors.MinioException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import br.edu.ifpb.psif.files.application.FileStorage;
import br.edu.ifpb.psif.shared.error.ExternalIntegrationException;
import br.edu.ifpb.psif.shared.error.ResourceNotFoundException;

/**
 * Storage de arquivos no MinIO, em bucket privado criado na primeira gravação.
 */
@Component
public class MinioFileStorage implements FileStorage {

    private static final Logger log = LoggerFactory.getLogger(MinioFileStorage.class);

    private static final String UNAVAILABLE = "Não foi possível acessar os arquivos agora. Tente novamente.";

    private static final String NOT_FOUND = "Arquivo não encontrado.";

    private static final String NO_SUCH_KEY = "NoSuchKey";

    private static final long DEFAULT_PART_SIZE = -1L;

    private final MinioClient client;
    private final String bucket;
    private volatile boolean bucketReady;

    /**
     * Cria o storage do MinIO.
     *
     * @param client cliente do MinIO
     * @param properties conexão com o storage
     */
    public MinioFileStorage(MinioClient client, StorageProperties properties) {
        this.client = client;
        this.bucket = properties.bucket();
    }

    @Override
    public void put(String key, byte[] content, String contentType) {
        try {
            ensureBucket();
            client.putObject(PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(key)
                    .stream(new ByteArrayInputStream(content), (long) content.length, DEFAULT_PART_SIZE)
                    .contentType(contentType)
                    .build());
        } catch (MinioException | RuntimeException exception) {
            throw new ExternalIntegrationException(UNAVAILABLE, exception);
        }
    }

    @Override
    public InputStream open(String key) {
        try {
            return client.getObject(GetObjectArgs.builder().bucket(bucket).object(key).build());
        } catch (ErrorResponseException exception) {
            if (NO_SUCH_KEY.equals(exception.errorResponse().code())) {
                log.warn("Conteúdo ausente no storage para a chave {}", key);
                throw new ResourceNotFoundException(NOT_FOUND);
            }
            throw new ExternalIntegrationException(UNAVAILABLE, exception);
        } catch (MinioException | RuntimeException exception) {
            throw new ExternalIntegrationException(UNAVAILABLE, exception);
        }
    }

    @Override
    public void delete(String key) {
        try {
            client.removeObject(RemoveObjectArgs.builder().bucket(bucket).object(key).build());
        } catch (MinioException | RuntimeException exception) {
            throw new ExternalIntegrationException(UNAVAILABLE, exception);
        }
    }

    private void ensureBucket() throws MinioException {
        if (bucketReady) {
            return;
        }

        synchronized (this) {
            if (bucketReady) {
                return;
            }
            if (!client.bucketExists(BucketExistsArgs.builder().bucket(bucket).build())) {
                client.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
            }
            bucketReady = true;
        }
    }
}
