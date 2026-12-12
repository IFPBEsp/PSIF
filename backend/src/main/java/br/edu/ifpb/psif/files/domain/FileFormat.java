package br.edu.ifpb.psif.files.domain;

import java.util.Arrays;
import java.util.Optional;

/**
 * Formatos de arquivo aceitos pelo sistema, reconhecidos pela assinatura no início do conteúdo.
 * <p>
 * O tipo declarado pelo navegador e a extensão do nome não decidem o formato.
 */
public enum FileFormat {
    PDF("application/pdf", new byte[] {'%', 'P', 'D', 'F', '-'}),
    JPEG("image/jpeg", new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF}),
    PNG("image/png", new byte[] {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'});

    private final String contentType;
    private final byte[] signature;

    FileFormat(String contentType, byte[] signature) {
        this.contentType = contentType;
        this.signature = signature;
    }

    /**
     * Reconhece o formato pelo início do conteúdo.
     *
     * @param content conteúdo completo do arquivo
     * @return o formato reconhecido, ou vazio quando o conteúdo não é de um formato aceito
     */
    public static Optional<FileFormat> detect(byte[] content) {
        if (content == null) {
            return Optional.empty();
        }

        return Arrays.stream(values())
                .filter(format -> format.matches(content))
                .findFirst();
    }

    /**
     * Retorna o tipo de conteúdo do formato.
     *
     * @return o tipo MIME
     */
    public String contentType() {
        return contentType;
    }

    private boolean matches(byte[] content) {
        if (content.length < signature.length) {
            return false;
        }

        return Arrays.equals(content, 0, signature.length, signature, 0, signature.length);
    }
}
