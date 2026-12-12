package br.edu.ifpb.psif.files.domain;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acesso aos arquivos registrados.
 */
public interface StoredFileRepository extends JpaRepository<StoredFile, UUID> {

    /**
     * Lista os arquivos de um registro dono, do mais recente para o mais antigo.
     *
     * @param ownerType tipo do dono
     * @param ownerId id do registro dono
     * @return os arquivos do dono
     */
    List<StoredFile> findByOwnerTypeAndOwnerIdOrderByUploadedAtDesc(String ownerType, UUID ownerId);
}
