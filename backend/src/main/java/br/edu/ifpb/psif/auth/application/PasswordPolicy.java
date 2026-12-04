package br.edu.ifpb.psif.auth.application;

import java.util.regex.Pattern;

import br.edu.ifpb.psif.shared.error.BusinessRuleException;

/**
 * Aplica a regra de senha do cadastro: no mínimo 8 caracteres, com letras e números.
 */
public final class PasswordPolicy {

    /**
     * Tamanho mínimo da senha.
     */
    public static final int MIN_LENGTH = 8;

    private static final Pattern LETTER = Pattern.compile("[A-Za-z]");

    private static final Pattern DIGIT = Pattern.compile("\\d");

    private static final String INVALID_PASSWORD_DETAIL =
            "A senha deve ter no mínimo 8 caracteres, com letras e números.";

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
        if (!isValid(password)) {
            throw new BusinessRuleException(INVALID_PASSWORD_DETAIL);
        }
    }
}
