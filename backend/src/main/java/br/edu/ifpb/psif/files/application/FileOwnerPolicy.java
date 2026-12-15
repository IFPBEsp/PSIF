package br.edu.ifpb.psif.files.application;

import java.util.UUID;

import br.edu.ifpb.psif.files.domain.FileKind;
import br.edu.ifpb.psif.users.domain.User;

/**
 * Regra de acesso aos arquivos de um tipo de registro dono.
 * <p>
 * O módulo dono do registro implementa a política e a publica como bean. Quem vê o registro lista
 * e baixa os arquivos; quem gerencia o registro envia e remove ({@code RG-12}).
 */
public interface FileOwnerPolicy {

    /**
     * Mensagem padrão quando o registro já tem a quantidade máxima de anexos.
     */
    String DEFAULT_LIMIT_MESSAGE = "Cada registro aceita até 5 anexos. Remova um anexo para enviar outro.";

    /**
     * Retorna o identificador do tipo de dono, em {@code UPPER_SNAKE_CASE}.
     *
     * @return o tipo de dono, como {@code STUDENT_PHOTO}
     */
    String type();

    /**
     * Retorna as regras de envio dos arquivos deste dono.
     *
     * @return foto ou anexo
     */
    FileKind kind();

    /**
     * Indica se o usuário vê o registro dono.
     *
     * @param user conta da sessão
     * @param ownerId id do registro dono
     * @return verdadeiro quando o registro existe e o usuário pode vê-lo
     */
    boolean canView(User user, UUID ownerId);

    /**
     * Indica se o usuário pode enviar e remover arquivos do registro dono.
     *
     * @param user conta da sessão
     * @param ownerId id do registro dono
     * @return verdadeiro quando o usuário gerencia o registro
     */
    boolean canManage(User user, UUID ownerId);

    /**
     * Retorna a mensagem mostrada quando o registro já tem a quantidade máxima de anexos.
     *
     * @return a mensagem do PRD da tela dona
     */
    default String limitMessage() {
        return DEFAULT_LIMIT_MESSAGE;
    }
}
