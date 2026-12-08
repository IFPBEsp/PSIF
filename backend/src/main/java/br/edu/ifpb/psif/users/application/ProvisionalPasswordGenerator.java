package br.edu.ifpb.psif.users.application;

import java.security.SecureRandom;

/**
 * Gera a senha provisória usada no cadastro e na redefinição de credenciais.
 * <p>
 * A senha tem 12 caracteres, sempre com ao menos uma letra e um dígito, e não usa os caracteres
 * ambíguos {@code O}, {@code 0}, {@code l} e {@code 1}. A geração usa {@link SecureRandom}.
 */
public final class ProvisionalPasswordGenerator {

    /**
     * Tamanho da senha provisória gerada.
     */
    public static final int LENGTH = 12;

    private static final char[] LETTERS =
            "abcdefghijkmnopqrstuvwxyzABCDEFGHJKLMNPQRSTUVWXYZ".toCharArray();

    private static final char[] DIGITS = "23456789".toCharArray();

    private static final char[] ALPHABET = alphabet();

    private static final SecureRandom RANDOM = new SecureRandom();

    private ProvisionalPasswordGenerator() {
    }

    /**
     * Gera uma senha provisória válida e sem caracteres ambíguos.
     *
     * @return a senha gerada
     */
    public static String generate() {
        char[] password = new char[LENGTH];
        password[0] = randomOf(LETTERS);
        password[1] = randomOf(DIGITS);

        for (int index = 2; index < LENGTH; index++) {
            password[index] = randomOf(ALPHABET);
        }

        shuffle(password);

        return new String(password);
    }

    private static char randomOf(char[] source) {
        return source[RANDOM.nextInt(source.length)];
    }

    private static void shuffle(char[] password) {
        for (int index = password.length - 1; index > 0; index--) {
            int swap = RANDOM.nextInt(index + 1);
            char current = password[index];
            password[index] = password[swap];
            password[swap] = current;
        }
    }

    private static char[] alphabet() {
        char[] alphabet = new char[LETTERS.length + DIGITS.length];
        System.arraycopy(LETTERS, 0, alphabet, 0, LETTERS.length);
        System.arraycopy(DIGITS, 0, alphabet, LETTERS.length, DIGITS.length);

        return alphabet;
    }
}
