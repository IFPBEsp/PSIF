package br.edu.ifpb.psif.auth.application;

import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

import br.edu.ifpb.psif.shared.error.BusinessRuleException;

/**
 * Aplica a regra de senha do cadastro: no mínimo 8 caracteres, com letras e números, e no máximo
 * 72 bytes em UTF-8, limite do bcrypt.
 */
public final class PasswordPolicy {

    /**
     * Tamanho mínimo da senha.
     */
    public static final int MIN_LENGTH = 8;

    /**
     * Tamanho máximo da senha, em bytes UTF-8, porque o bcrypt só considera os primeiros 72.
     */
    public static final int MAX_BYTES = 72;

    private static final Pattern LETTER = Pattern.compile("[A-Za-z]");

    private static final Pattern DIGIT = Pattern.compile("\\d");

    private static final String INVALID_PASSWORD_DETAIL =
            "A senha deve ter no mínimo 8 caracteres, com letras e números.";

    private static final String TOO_LONG_DETAIL =
            "A senha deve ter no máximo 72 caracteres.";

    private PasswordPolicy() {
    }

    /**
     * Indica se a senha atende à regra de senha.
     *
     * @param password senha informada
     * @return verdadeiro quando a senha é válida
     */
    public static boolean isValid(String password) {
        return password != null
                && password.length() >= MIN_LENGTH
                && withinMaximumSize(password)
                && LETTER.matcher(password).find()
                && DIGIT.matcher(password).find();
    }

    /**
     * Valida a senha e interrompe o fluxo quando ela não atende à regra.
     *
     * @param password senha informada
     * @throws BusinessRuleException quando a senha não atende à regra
     */
    public static void validate(String password) {
        if (password != null && !withinMaximumSize(password)) {
            throw new BusinessRuleException(TOO_LONG_DETAIL);
        }

        if (!isValid(password)) {
            throw new BusinessRuleException(INVALID_PASSWORD_DETAIL);
        }
    }

    private static boolean withinMaximumSize(String password) {
        return password.getBytes(StandardCharsets.UTF_8).length <= MAX_BYTES;
    }
}
