package br.edu.ifpb.psif.files.domain;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Arquivo guardado no storage e vinculado a um registro dono.
 */
@Entity
@Table(name = "files")
public class StoredFile {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "owner_type", nullable = false, length = 40)
    private String ownerType;

    @Column(name = "owner_id", nullable = false)
    private UUID ownerId;

    @Column(name = "original_name", nullable = false, length = 255)
    private String originalName;

    @Column(name = "content_type", nullable = false, length = 100)
    private String contentType;

    @Column(name = "size_bytes", nullable = false)
    private long sizeBytes;

    @Column(name = "storage_key", nullable = false, length = 100)
    private String storageKey;

    @Column(name = "uploaded_by", nullable = false)
    private UUID uploadedBy;

    @Column(name = "uploaded_at", nullable = false)
    private Instant uploadedAt;

    /**
     * Construtor exigido pelo JPA.
     */
    protected StoredFile() {
    }

    /**
     * Registra um arquivo já gravado no storage.
     *
     * @param owner registro dono
     * @param originalName nome do arquivo enviado
     * @param format formato reconhecido pelo conteúdo
     * @param sizeBytes tamanho em bytes
     * @param storageKey chave do conteúdo no storage
     * @param uploadedBy conta que enviou
     * @param uploadedAt instante do envio
     * @return o arquivo registrado
     */
    public static StoredFile register(
            FileOwner owner,
            String originalName,
            FileFormat format,
            long sizeBytes,
            String storageKey,
            UUID uploadedBy,
            Instant uploadedAt) {
        StoredFile file = new StoredFile();
        file.ownerType = owner.type();
        file.ownerId = owner.id();
        file.originalName = originalName;
        file.contentType = format.contentType();
        file.sizeBytes = sizeBytes;
        file.storageKey = storageKey;
        file.uploadedBy = uploadedBy;
        file.uploadedAt = uploadedAt;
        return file;
    }

    /**
     * Retorna o registro dono do arquivo.
     *
     * @return o dono
     */
    public FileOwner owner() {
        return new FileOwner(ownerType, ownerId);
    }

    public UUID getId() {
        return id;
    }

    public String getOriginalName() {
        return originalName;
    }

    public String getContentType() {
        return contentType;
    }

    public long getSizeBytes() {
        return sizeBytes;
    }

    public String getStorageKey() {
        return storageKey;
    }

    public UUID getUploadedBy() {
        return uploadedBy;
    }

    public Instant getUploadedAt() {
        return uploadedAt;
    }
}
