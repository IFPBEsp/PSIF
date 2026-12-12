package br.edu.ifpb.psif.files.application;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import br.edu.ifpb.psif.files.domain.FileFormat;
import br.edu.ifpb.psif.files.domain.FileKind;
import br.edu.ifpb.psif.files.domain.FileOwner;
import br.edu.ifpb.psif.files.domain.StoredFile;
import br.edu.ifpb.psif.files.domain.StoredFileRepository;
import br.edu.ifpb.psif.shared.error.AccessDeniedProblem;
import br.edu.ifpb.psif.shared.error.BusinessRuleException;
import br.edu.ifpb.psif.shared.error.ResourceNotFoundException;
import br.edu.ifpb.psif.users.domain.User;
import br.edu.ifpb.psif.users.domain.UserRepository;

/**
 * Casos de uso dos arquivos vinculados a registros donos.
 * <p>
 * A permissão vem sempre do registro dono: quem não vê o registro recebe a mesma resposta de
 * arquivo inexistente ({@code RG-12}, {@code RG-13}). Os limites de {@code RG-16} são conferidos
 * pelo conteúdo, antes de qualquer gravação.
 */
@Service
public class FileService {

    static final String FILE_NOT_FOUND = "Arquivo não encontrado.";

    static final String OWNER_NOT_FOUND = "Registro não encontrado.";

    private static final Logger log = LoggerFactory.getLogger(FileService.class);

    private static final int MAX_NAME_LENGTH = 255;

    private static final String DEFAULT_NAME = "arquivo";

    private final FileOwnerPolicies policies;
    private final StoredFileRepository files;
    private final FileStorage storage;
    private final FileOwnerLock ownerLock;
    private final UserRepository users;

    /**
     * Cria o serviço de arquivos.
     *
     * @param policies políticas dos tipos de dono
     * @param files repositório de arquivos
     * @param storage storage do conteúdo
     * @param ownerLock trava por dono
     * @param users contas, para o nome de quem enviou
     */
    public FileService(
            FileOwnerPolicies policies,
            StoredFileRepository files,
            FileStorage storage,
            FileOwnerLock ownerLock,
            UserRepository users) {
        this.policies = policies;
        this.files = files;
        this.storage = storage;
        this.ownerLock = ownerLock;
        this.users = users;
    }

    /**
     * Lista os arquivos de um registro dono.
     *
     * @param user conta da sessão
     * @param owner registro dono
     * @return os arquivos, do mais recente para o mais antigo
     * @throws ResourceNotFoundException quando o tipo é desconhecido ou o usuário não vê o registro
     */
    @Transactional(readOnly = true)
    public List<FileView> list(User user, FileOwner owner) {
        visiblePolicy(user, owner, OWNER_NOT_FOUND);

        return views(files.findByOwnerTypeAndOwnerIdOrderByUploadedAtDesc(owner.type(), owner.id()));
    }

    /**
     * Envia um arquivo para um registro dono. Em donos de foto, o novo arquivo substitui o atual.
     *
     * @param user conta da sessão
     * @param owner registro dono
     * @param upload arquivo recebido
     * @return os dados do arquivo gravado
     * @throws ResourceNotFoundException quando o tipo é desconhecido ou o usuário não vê o registro
     * @throws AccessDeniedException quando o usuário vê, mas não gerencia o registro
     * @throws BusinessRuleException quando o arquivo está fora de {@code RG-16}
     */
    @Transactional
    public FileView upload(User user, FileOwner owner, FileUpload upload) {
        FileOwnerPolicy policy = managedPolicy(user, owner, OWNER_NOT_FOUND);
        FileKind kind = policy.kind();
        FileFormat format = kind.accept(upload.content())
                .orElseThrow(() -> new BusinessRuleException(kind.rejectionMessage()));

        ownerLock.lock(owner);
        List<StoredFile> existing = files.findByOwnerTypeAndOwnerIdOrderByUploadedAtDesc(owner.type(), owner.id());
        if (!kind.replacesExisting() && existing.size() >= kind.maxPerOwner()) {
            throw new BusinessRuleException(policy.limitMessage());
        }

        String key = storageKey(owner);
        storage.put(key, upload.content(), format.contentType());

        StoredFile saved;
        try {
            if (kind.replacesExisting()) {
                files.deleteAll(existing);
            }
            saved = files.saveAndFlush(StoredFile.register(
                    owner,
                    sanitizeName(upload.originalName()),
                    format,
                    upload.content().length,
                    key,
                    user.getId(),
                    Instant.now()));
        } catch (RuntimeException exception) {
            deleteQuietly(key);
            throw exception;
        }

        if (kind.replacesExisting()) {
            afterCommit(existing.stream().map(StoredFile::getStorageKey).toList());
        }

        return views(List.of(saved)).getFirst();
    }

    /**
     * Abre o conteúdo de um arquivo.
     *
     * @param user conta da sessão
     * @param fileId id do arquivo
     * @return o conteúdo com nome e tipo originais
     * @throws ResourceNotFoundException quando o arquivo não existe ou o usuário não vê o dono
     */
    @Transactional(readOnly = true)
    public FileContent open(User user, UUID fileId) {
        StoredFile file = files.findById(fileId)
                .orElseThrow(() -> new ResourceNotFoundException(FILE_NOT_FOUND));
        visiblePolicy(user, file.owner(), FILE_NOT_FOUND);

        return new FileContent(
                file.getOriginalName(),
                file.getContentType(),
                file.getSizeBytes(),
                storage.open(file.getStorageKey()));
    }

    /**
     * Remove um arquivo, apagando o registro e, depois da confirmação, o conteúdo no storage.
     *
     * @param user conta da sessão
     * @param fileId id do arquivo
     * @throws ResourceNotFoundException quando o arquivo não existe ou o usuário não vê o dono
     * @throws AccessDeniedException quando o usuário vê, mas não gerencia o registro
     */
    @Transactional
    public void delete(User user, UUID fileId) {
        StoredFile file = files.findById(fileId)
                .orElseThrow(() -> new ResourceNotFoundException(FILE_NOT_FOUND));
        managedPolicy(user, file.owner(), FILE_NOT_FOUND);

        files.delete(file);
        afterCommit(List.of(file.getStorageKey()));
    }

    private FileOwnerPolicy visiblePolicy(User user, FileOwner owner, String notFoundDetail) {
        FileOwnerPolicy policy = policies.find(owner.type())
                .orElseThrow(() -> new ResourceNotFoundException(notFoundDetail));

        if (owner.id() == null || !policy.canView(user, owner.id())) {
            throw new ResourceNotFoundException(notFoundDetail);
        }

        return policy;
    }

    private FileOwnerPolicy managedPolicy(User user, FileOwner owner, String notFoundDetail) {
        FileOwnerPolicy policy = visiblePolicy(user, owner, notFoundDetail);

        if (!policy.canManage(user, owner.id())) {
            throw new AccessDeniedException(AccessDeniedProblem.DETAIL);
        }

        return policy;
    }

    private List<FileView> views(List<StoredFile> stored) {
        Map<UUID, String> names = uploaderNames(stored.stream().map(StoredFile::getUploadedBy).toList());

        return stored.stream()
                .map(file -> new FileView(
                        file.getId(),
                        file.getOriginalName(),
                        file.getContentType(),
                        file.getSizeBytes(),
                        file.getUploadedAt(),
                        names.get(file.getUploadedBy())))
                .toList();
    }

    private Map<UUID, String> uploaderNames(Collection<UUID> ids) {
        if (ids.isEmpty()) {
            return Map.of();
        }

        return users.findAllById(ids.stream().distinct().toList()).stream()
                .collect(Collectors.toMap(User::getId, User::getName, (first, second) -> first));
    }

    private void afterCommit(List<String> keys) {
        if (keys.isEmpty()) {
            return;
        }

        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            keys.forEach(this::deleteQuietly);
            return;
        }

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                keys.forEach(FileService.this::deleteQuietly);
            }
        });
    }

    private void deleteQuietly(String key) {
        try {
            storage.delete(key);
        } catch (RuntimeException exception) {
            log.warn("Falha ao apagar o conteúdo do arquivo no storage; chave órfã: {}", key, exception);
        }
    }

    private static String storageKey(FileOwner owner) {
        return owner.type().toLowerCase(Locale.ROOT) + "/" + UUID.randomUUID();
    }

    static String sanitizeName(String originalName) {
        if (originalName == null) {
            return DEFAULT_NAME;
        }

        String baseName = originalName.substring(Math.max(
                originalName.lastIndexOf('/'), originalName.lastIndexOf('\\')) + 1);
        String clean = baseName.replaceAll("\\p{Cntrl}", "").strip();

        if (clean.isEmpty()) {
            return DEFAULT_NAME;
        }

        return clean.length() <= MAX_NAME_LENGTH ? clean : clean.substring(0, MAX_NAME_LENGTH);
    }
}
