package br.edu.ifpb.psif;

import org.testcontainers.containers.MinIOContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Cria o contêiner do MinIO usado pelos testes de integração, com a mesma imagem dos composes.
 */
public final class MinioTestContainers {

    private static final DockerImageName IMAGE = DockerImageName
            .parse("bitnamilegacy/minio:2025.7.23-debian-12-r0")
            .asCompatibleSubstituteFor("minio/minio");

    private MinioTestContainers() {
    }

    /**
     * Cria o contêiner do MinIO, ainda parado.
     *
     * <p>A imagem roda sem root e não tem o diretório {@code /data}, padrão do {@link MinIOContainer}.
     * Por isso o comando aponta para o diretório de dados da própria imagem.
     *
     * @return o contêiner do MinIO
     */
    public static MinIOContainer create() {
        MinIOContainer container = new MinIOContainer(IMAGE);
        container.withCommand("server", "/bitnami/minio/data", "--console-address", ":9001");
        return container;
    }
}
