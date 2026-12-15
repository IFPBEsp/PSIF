package br.edu.ifpb.psif.files.domain;

import java.util.Arrays;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes unitarios das regras de RG-16 e da deteccao de formato pelo conteudo.
 */
class FileKindTest {

    static final byte[] PDF = {'%', 'P', 'D', 'F', '-', '1', '.', '7'};
    static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 0x10};
    static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n', 0, 0};
    static final byte[] GIF = {'G', 'I', 'F', '8', '9', 'a'};

    private static final long MEGABYTE = 1024L * 1024L;

    @Test
    void shouldDetectEachAcceptedFormatBySignature() {
        assertThat(FileFormat.detect(PDF)).contains(FileFormat.PDF);
        assertThat(FileFormat.detect(JPEG)).contains(FileFormat.JPEG);
        assertThat(FileFormat.detect(PNG)).contains(FileFormat.PNG);
    }

    @Test
    void shouldNotDetectUnknownOrTruncatedContent() {
        assertThat(FileFormat.detect(GIF)).isEmpty();
        assertThat(FileFormat.detect(new byte[] {(byte) 0x89, 'P'})).isEmpty();
        assertThat(FileFormat.detect(new byte[0])).isEmpty();
        assertThat(FileFormat.detect(null)).isEmpty();
    }

    @Test
    void shouldAcceptOnlyJpegAndPngAsPhoto() {
        assertThat(FileKind.PHOTO.accept(JPEG)).contains(FileFormat.JPEG);
        assertThat(FileKind.PHOTO.accept(PNG)).contains(FileFormat.PNG);
        assertThat(FileKind.PHOTO.accept(PDF)).isEmpty();
        assertThat(FileKind.PHOTO.accept(GIF)).isEmpty();
    }

    @Test
    void shouldAcceptPdfJpegAndPngAsAttachment() {
        assertThat(FileKind.ATTACHMENT.accept(PDF)).contains(FileFormat.PDF);
        assertThat(FileKind.ATTACHMENT.accept(JPEG)).contains(FileFormat.JPEG);
        assertThat(FileKind.ATTACHMENT.accept(PNG)).contains(FileFormat.PNG);
        assertThat(FileKind.ATTACHMENT.accept(GIF)).isEmpty();
    }

    @Test
    void shouldRejectEmptyContent() {
        assertThat(FileKind.PHOTO.accept(new byte[0])).isEmpty();
        assertThat(FileKind.ATTACHMENT.accept(null)).isEmpty();
    }

    @Test
    void shouldAcceptPhotoUpToFiveMegabytes() {
        assertThat(FileKind.PHOTO.accept(sized(PNG, 5 * MEGABYTE))).contains(FileFormat.PNG);
        assertThat(FileKind.PHOTO.accept(sized(PNG, 5 * MEGABYTE + 1))).isEmpty();
    }

    @Test
    void shouldAcceptAttachmentUpToTenMegabytes() {
        assertThat(FileKind.ATTACHMENT.accept(sized(PDF, 10 * MEGABYTE))).contains(FileFormat.PDF);
        assertThat(FileKind.ATTACHMENT.accept(sized(PDF, 10 * MEGABYTE + 1))).isEmpty();
    }

    @Test
    void shouldReplacePhotoAndLimitAttachmentsToFive() {
        assertThat(FileKind.PHOTO.replacesExisting()).isTrue();
        assertThat(FileKind.ATTACHMENT.replacesExisting()).isFalse();
        assertThat(FileKind.ATTACHMENT.maxPerOwner()).isEqualTo(5);
    }

    @Test
    void shouldUseThePrdMessages() {
        assertThat(FileKind.PHOTO.rejectionMessage())
                .isEqualTo("A foto deve ser JPG ou PNG com até 5 MB. Escolha outro arquivo.");
        assertThat(FileKind.ATTACHMENT.rejectionMessage())
                .isEqualTo("O anexo não foi aceito. Envie um PDF, JPG ou PNG com até 10 MB.");
    }

    static byte[] sized(byte[] signature, long size) {
        byte[] content = Arrays.copyOf(signature, (int) size);
        return content;
    }
}
