package br.edu.ifpb.psif.users.domain;

import java.util.Locale;

import br.edu.ifpb.psif.shared.error.BusinessRuleException;

/**
 * Aplica a regra de domínio de e-mail por perfil (`RG-02`).
 * <p>
 * A mesma política é reutilizada pelo cadastro de aluno (`T07`), de professor (`T21`) e de
 * equipe (`T23`). A unicidade do e-mail continua sendo responsabilidade do cadastro e do banco;
 * esta política não consulta registros existentes.
 */
public final class EmailDomainPolicy {

    /**
     * Domínio exigido para o perfil Aluno.
     */
    public static final String STUDENT_DOMAIN = "@academico.ifpb.edu.br";

    /**
     * Domínio exigido para os perfis Professor e Psicopedagoga.
     */
    public static final String INSTITUTIONAL_DOMAIN = "@ifpb.edu.br";

    private static final String INVALID_EMAIL_DETAIL = "Informe um e-mail válido.";

    private static final String STUDENT_DOMAIN_DETAIL =
            "O e-mail do aluno deve terminar com " + STUDENT_DOMAIN + ".";

    private static final String INSTITUTIONAL_DOMAIN_DETAIL =
            "O e-mail deve terminar com " + INSTITUTIONAL_DOMAIN + ".";

    private EmailDomainPolicy() {
    }

    /**
     * Valida o domínio do e-mail conforme o perfil.
     *
     * @param role perfil da conta
     * @param email e-mail informado
     * @throws BusinessRuleException quando o e-mail é inválido ou está fora do domínio do perfil
     */
    public static void validate(UserRole role, String email) {
        String normalized = normalize(email);

        if (!hasEmailShape(normalized)) {
            throw new BusinessRuleException(INVALID_EMAIL_DETAIL);
        }

        if (role == UserRole.STUDENT) {
            requireDomain(normalized, STUDENT_DOMAIN, STUDENT_DOMAIN_DETAIL);
            return;
        }

        if (role == UserRole.TEACHER || role == UserRole.PSYCHOPEDAGOGUE) {
            requireDomain(normalized, INSTITUTIONAL_DOMAIN, INSTITUTIONAL_DOMAIN_DETAIL);
        }
    }

    /**
     * Normaliza o e-mail removendo espaços das extremidades e ignorando maiúsculas e minúsculas.
     *
     * @param email e-mail informado
     * @return o e-mail normalizado, vazio quando nulo
     */
    public static String normalize(String email) {
        if (email == null) {
            return "";
        }

        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static void requireDomain(String email, String domain, String detail) {
        if (!email.endsWith(domain)) {
            throw new BusinessRuleException(detail);
        }
    }

    private static boolean hasEmailShape(String email) {
        int at = email.indexOf('@');
        if (at <= 0 || at != email.lastIndexOf('@') || at == email.length() - 1) {
            return false;
        }

        return email.substring(at + 1).contains(".");
    }
}
