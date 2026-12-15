package br.edu.ifpb.psif.files.application;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

import br.edu.ifpb.psif.files.domain.FileKind;
import br.edu.ifpb.psif.files.domain.FileOwner;
import br.edu.ifpb.psif.files.domain.StoredFile;
import br.edu.ifpb.psif.files.domain.StoredFileRepository;
import br.edu.ifpb.psif.shared.error.BusinessRuleException;
import br.edu.ifpb.psif.shared.error.ExternalIntegrationException;
import br.edu.ifpb.psif.shared.error.ResourceNotFoundException;
import br.edu.ifpb.psif.users.domain.User;
import br.edu.ifpb.psif.users.domain.UserRepository;
import br.edu.ifpb.psif.users.domain.UserRole;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyIterable;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Testes unitarios dos casos de uso de arquivos, com storage em memoria e banco simulado.
 */
class FileServiceTest {

    private static final String ATTACHMENTS = "TEST_ATTACHMENTS";
    private static final String PHOTOS = "TEST_PHOTO";
    private static final String PHOTO_MESSAGE = "A foto deve ser JPG ou PNG com até 5 MB. Escolha outro arquivo.";
    private static final String ATTACHMENT_MESSAGE = "O anexo não foi aceito. Envie um PDF, JPG ou PNG com até 10 MB.";

    private final List<StoredFile> rows = new ArrayList<>();

    private StoredFileRepository repository;
    private FileOwnerLock ownerLock;
    private InMemoryFileStorage storage;
    private TestPolicy attachments;
    private TestPolicy photos;
    private FileService service;
    private User user;

    @BeforeEach
    void setUp() {
        repository = statefulRepository();
        ownerLock = mock(FileOwnerLock.class);
        storage = new InMemoryFileStorage();
        attachments = new TestPolicy(ATTACHMENTS, FileKind.ATTACHMENT);
        photos = new TestPolicy(PHOTOS, FileKind.PHOTO);
        user = user("Ana Psicopedagoga");

        UserRepository users = mock(UserRepository.class);
        when(users.findAllById(anyIterable())).thenReturn(List.of(user));

        service = new FileService(
                new FileOwnerPolicies(List.of(attachments, photos)), repository, storage, ownerLock, users);
    }

    @Test
    void shouldStoreAttachmentAndReturnDataWithoutStorageKey() {
        FileOwner owner = attachmentOwner();

        FileView view = service.upload(user, owner, new FileUpload("Laudo.pdf", pdf()));

        assertThat(view.name()).isEqualTo("Laudo.pdf");
        assertThat(view.contentType()).isEqualTo("application/pdf");
        assertThat(view.sizeBytes()).isEqualTo(pdf().length);
        assertThat(view.uploadedByName()).isEqualTo("Ana Psicopedagoga");
        assertThat(view.uploadedAt()).isNotNull();
        assertThat(rows).hasSize(1);
        assertThat(storage.keys()).containsExactly(rows.getFirst().getStorageKey());
        assertThat(rows.getFirst().getStorageKey()).startsWith("test_attachments/");
    }

    @Test
    void shouldTreatUnknownOwnerTypeAsNotFound() {
        FileOwner owner = new FileOwner("UNKNOWN_OWNER", UUID.randomUUID());

        assertThatThrownBy(() -> service.upload(user, owner, new FileUpload("Laudo.pdf", pdf())))
                .isInstanceOf(ResourceNotFoundException.class);
        assertThatThrownBy(() -> service.list(user, owner)).isInstanceOf(ResourceNotFoundException.class);
        assertNothingStored();
    }

    @Test
    void shouldTreatOwnerOutsideVisibilityAsNotFound() {
        attachments.view = false;
        FileOwner owner = attachmentOwner();

        assertThatThrownBy(() -> service.list(user, owner))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage(FileService.OWNER_NOT_FOUND);
        assertThatThrownBy(() -> service.upload(user, owner, new FileUpload("Laudo.pdf", pdf())))
                .isInstanceOf(ResourceNotFoundException.class);
        assertNothingStored();
    }

    @Test
    void shouldAnswerHiddenFileExactlyLikeMissingFile() {
        UUID fileId = service.upload(user, attachmentOwner(), new FileUpload("Laudo.pdf", pdf())).id();
        attachments.view = false;

        Throwable hidden = catchThrowable(() -> service.open(user, fileId));
        Throwable missing = catchThrowable(() -> service.open(user, UUID.randomUUID()));

        assertThat(hidden).isInstanceOf(ResourceNotFoundException.class);
        assertThat(missing).isInstanceOf(ResourceNotFoundException.class);
        assertThat(hidden.getMessage()).isEqualTo(missing.getMessage());
    }

    @Test
    void shouldDenyUploadAndDeleteToViewerWhoDoesNotManage() {
        UUID fileId = service.upload(user, attachmentOwner(), new FileUpload("Laudo.pdf", pdf())).id();
        attachments.manage = false;

        assertThatThrownBy(() -> service.upload(user, attachmentOwner(), new FileUpload("Outro.pdf", pdf())))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> service.delete(user, fileId)).isInstanceOf(AccessDeniedException.class);
        assertThat(rows).hasSize(1);
        assertThat(storage.keys()).hasSize(1);
    }

    @Test
    void shouldRejectAttachmentOutsideFormatWithPrdMessage() {
        byte[] gif = {'G', 'I', 'F', '8', '9', 'a'};

        assertThatThrownBy(() -> service.upload(user, attachmentOwner(), new FileUpload("foto.png", gif)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage(ATTACHMENT_MESSAGE);
        assertNothingStored();
    }

    @Test
    void shouldRejectPdfAsPhotoWithPrdMessage() {
        assertThatThrownBy(() -> service.upload(user, photoOwner(), new FileUpload("foto.pdf", pdf())))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage(PHOTO_MESSAGE);
        assertNothingStored();
    }

    @Test
    void shouldRejectSixthAttachmentWithDefaultLimitMessage() {
        FileOwner owner = attachmentOwner();
        for (int index = 0; index < 5; index++) {
            service.upload(user, owner, new FileUpload("Anexo " + index + ".pdf", pdf()));
        }

        assertThatThrownBy(() -> service.upload(user, owner, new FileUpload("Sexto.pdf", pdf())))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage(FileOwnerPolicy.DEFAULT_LIMIT_MESSAGE);
        assertThat(rows).hasSize(5);
        assertThat(storage.keys()).hasSize(5);
    }

    @Test
    void shouldUseLimitMessageFromOwnerPolicy() {
        attachments.limitMessage = "Cada seção aceita até 5 anexos. Remova um anexo para enviar outro.";
        FileOwner owner = attachmentOwner();
        for (int index = 0; index < 5; index++) {
            service.upload(user, owner, new FileUpload("Anexo " + index + ".pdf", pdf()));
        }

        assertThatThrownBy(() -> service.upload(user, owner, new FileUpload("Sexto.pdf", pdf())))
                .hasMessage("Cada seção aceita até 5 anexos. Remova um anexo para enviar outro.");
    }

    @Test
    void shouldCountAttachmentsPerOwner() {
        FileOwner first = attachmentOwner();
        for (int index = 0; index < 5; index++) {
            service.upload(user, first, new FileUpload("Anexo " + index + ".pdf", pdf()));
        }

        FileView other = service.upload(user, attachmentOwner(), new FileUpload("Outro.pdf", pdf()));

        assertThat(other.id()).isNotNull();
    }

    @Test
    void shouldLockOwnerBeforeCountingFiles() {
        FileOwner owner = attachmentOwner();

        service.upload(user, owner, new FileUpload("Laudo.pdf", pdf()));

        InOrder order = inOrder(ownerLock, repository);
        order.verify(ownerLock).lock(owner);
        order.verify(repository).findByOwnerTypeAndOwnerIdOrderByUploadedAtDesc(owner.type(), owner.id());
    }

    @Test
    void shouldReplaceCurrentPhoto() {
        FileOwner owner = photoOwner();
        service.upload(user, owner, new FileUpload("antiga.png", png()));
        String oldKey = rows.getFirst().getStorageKey();

        FileView current = service.upload(user, owner, new FileUpload("nova.jpg", jpeg()));

        assertThat(rows).singleElement().satisfies(row -> assertThat(row.getId()).isEqualTo(current.id()));
        assertThat(current.contentType()).isEqualTo("image/jpeg");
        assertThat(storage.keys()).doesNotContain(oldKey).hasSize(1);
    }

    @Test
    void shouldRemoveNewContentWhenDatabaseFails() {
        doThrow(new DataIntegrityViolationException("falha")).when(repository).saveAndFlush(any());

        assertThatThrownBy(() -> service.upload(user, attachmentOwner(), new FileUpload("Laudo.pdf", pdf())))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertNothingStored();
    }

    @Test
    void shouldNotRegisterFileWhenStorageFails() {
        storage.failPuts();

        assertThatThrownBy(() -> service.upload(user, attachmentOwner(), new FileUpload("Laudo.pdf", pdf())))
                .isInstanceOf(ExternalIntegrationException.class);
        assertThat(rows).isEmpty();
    }

    @Test
    void shouldDeleteRowAndContent() {
        UUID fileId = service.upload(user, attachmentOwner(), new FileUpload("Laudo.pdf", pdf())).id();

        service.delete(user, fileId);

        assertNothingStored();
        assertThatThrownBy(() -> service.open(user, fileId)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void shouldKeepDeletionWhenStorageFailsToDeleteContent() {
        UUID fileId = service.upload(user, attachmentOwner(), new FileUpload("Laudo.pdf", pdf())).id();
        storage.failDeleteOf(rows.getFirst().getStorageKey());

        service.delete(user, fileId);

        assertThat(rows).isEmpty();
    }

    @Test
    void shouldOpenVisibleFileWithOriginalNameAndType() throws IOException {
        UUID fileId = service.upload(user, attachmentOwner(), new FileUpload("Laudo.pdf", pdf())).id();
        attachments.manage = false;

        FileContent content = service.open(user, fileId);

        assertThat(content.name()).isEqualTo("Laudo.pdf");
        assertThat(content.contentType()).isEqualTo("application/pdf");
        assertThat(content.sizeBytes()).isEqualTo(pdf().length);
        try (InputStream stream = content.stream()) {
            assertThat(stream.readAllBytes()).isEqualTo(pdf());
        }
    }

    @Test
    void shouldListFilesOfOwnerOnly() {
        FileOwner owner = attachmentOwner();
        service.upload(user, owner, new FileUpload("Primeiro.pdf", pdf()));
        service.upload(user, attachmentOwner(), new FileUpload("De outro.pdf", pdf()));

        List<FileView> listed = service.list(user, owner);

        assertThat(listed).extracting(FileView::name).containsExactly("Primeiro.pdf");
    }

    @Test
    void shouldSanitizeOriginalName() {
        assertThat(FileService.sanitizeName("C:\\fakepath\\Laudo.pdf")).isEqualTo("Laudo.pdf");
        assertThat(FileService.sanitizeName("../../etc/passwd")).isEqualTo("passwd");
        assertThat(FileService.sanitizeName("  nome\u0000.pdf ")).isEqualTo("nome.pdf");
        assertThat(FileService.sanitizeName("   ")).isEqualTo("arquivo");
        assertThat(FileService.sanitizeName(null)).isEqualTo("arquivo");
        assertThat(FileService.sanitizeName("a".repeat(300) + ".pdf")).hasSize(255);
    }

    private void assertNothingStored() {
        assertThat(rows).isEmpty();
        assertThat(storage.keys()).isEmpty();
    }

    private static Throwable catchThrowable(Runnable action) {
        try {
            action.run();
            return null;
        } catch (RuntimeException exception) {
            return exception;
        }
    }

    private StoredFileRepository statefulRepository() {
        StoredFileRepository mock = mock(StoredFileRepository.class);

        when(mock.findByOwnerTypeAndOwnerIdOrderByUploadedAtDesc(anyString(), any())).thenAnswer(invocation -> {
            FileOwner owner = new FileOwner(invocation.getArgument(0), invocation.getArgument(1));
            return rows.stream()
                    .filter(row -> row.owner().equals(owner))
                    .sorted(Comparator.comparing(StoredFile::getUploadedAt).reversed())
                    .toList();
        });
        when(mock.saveAndFlush(any())).thenAnswer(invocation -> {
            StoredFile file = invocation.getArgument(0);
            ReflectionTestUtils.setField(file, "id", UUID.randomUUID());
            rows.add(file);
            return file;
        });
        when(mock.findById(any())).thenAnswer(invocation -> rows.stream()
                .filter(row -> row.getId().equals(invocation.getArgument(0)))
                .findFirst());
        doAnswer(invocation -> {
            Iterable<StoredFile> removed = invocation.getArgument(0);
            removed.forEach(rows::remove);
            return null;
        }).when(mock).deleteAll(anyIterable());
        doAnswer(invocation -> rows.remove((StoredFile) invocation.getArgument(0)))
                .when(mock).delete(any(StoredFile.class));

        return mock;
    }

    private static FileOwner attachmentOwner() {
        return new FileOwner(ATTACHMENTS, UUID.randomUUID());
    }

    private static FileOwner photoOwner() {
        return new FileOwner(PHOTOS, UUID.randomUUID());
    }

    private static User user(String name) {
        User user = User.createAwaitingFirstAccess(
                name, "ana@ifpb.edu.br", "{bcrypt}hash", UserRole.PSYCHOPEDAGOGUE, "Psicopedagoga");
        ReflectionTestUtils.setField(user, "id", UUID.randomUUID());
        return user;
    }

    private static byte[] pdf() {
        return new byte[] {'%', 'P', 'D', 'F', '-', '1', '.', '7'};
    }

    private static byte[] png() {
        return new byte[] {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n', 0, 0};
    }

    private static byte[] jpeg() {
        return new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 0x10};
    }

    private static final class TestPolicy implements FileOwnerPolicy {

        private final String type;
        private final FileKind kind;
        private boolean view = true;
        private boolean manage = true;
        private String limitMessage = DEFAULT_LIMIT_MESSAGE;

        private TestPolicy(String type, FileKind kind) {
            this.type = type;
            this.kind = kind;
        }

        @Override
        public String type() {
            return type;
        }

        @Override
        public FileKind kind() {
            return kind;
        }

        @Override
        public boolean canView(User user, UUID ownerId) {
            return view;
        }

        @Override
        public boolean canManage(User user, UUID ownerId) {
            return manage;
        }

        @Override
        public String limitMessage() {
            return limitMessage;
        }
    }
}
