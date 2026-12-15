package br.edu.ifpb.psif.files.domain;

import java.util.Optional;
import java.util.Set;

/**
 * Regras de envio de cada tipo de arquivo, conforme {@code RG-16}.
 */
public enum FileKind {
    PHOTO(
            Set.of(FileFormat.JPEG, FileFormat.PNG),
            5L * FileKind.MEGABYTE,
            1,
            "A foto deve ser JPG ou PNG com até 5 MB. Escolha outro arquivo."),
    ATTACHMENT(
            Set.of(FileFormat.PDF, FileFormat.JPEG, FileFormat.PNG),
            10L * FileKind.MEGABYTE,
            5,
            "O anexo não foi aceito. Envie um PDF, JPG ou PNG com até 10 MB.");

    private static final long MEGABYTE = 1024L * 1024L;

    private final Set<FileFormat> formats;
    private final long maxBytes;
    private final int maxPerOwner;
    private final String rejectionMessage;

    FileKind(Set<FileFormat> formats, long maxBytes, int maxPerOwner, String rejectionMessage) {
        this.formats = formats;
        this.maxBytes = maxBytes;
        this.maxPerOwner = maxPerOwner;
        this.rejectionMessage = rejectionMessage;
    }

    /**
     * Confere formato e tamanho do conteúdo.
     *
     * @param content conteúdo completo do arquivo
     * @return o formato aceito, ou vazio quando o arquivo está fora das regras
     */
    public Optional<FileFormat> accept(byte[] content) {
        if (content == null || content.length == 0 || content.length > maxBytes) {
            return Optional.empty();
        }

        return FileFormat.detect(content).filter(formats::contains);
    }

    /**
     * Indica se um novo arquivo substitui os existentes, em vez de ser recusado pelo limite.
     *
     * @return verdadeiro quando o dono guarda um único arquivo que é trocado a cada envio
     */
    public boolean replacesExisting() {
        return maxPerOwner == 1;
    }

    /**
     * Retorna a quantidade máxima de arquivos por dono.
     *
     * @return o limite por registro dono
     */
    public int maxPerOwner() {
        return maxPerOwner;
    }

    /**
     * Retorna o tamanho máximo do arquivo.
     *
     * @return o tamanho máximo em bytes
     */
    public long maxBytes() {
        return maxBytes;
    }

    /**
     * Retorna a mensagem do PRD para arquivo fora do formato ou do tamanho.
     *
     * @return a mensagem para o usuário
     */
    public String rejectionMessage() {
        return rejectionMessage;
    }
}
