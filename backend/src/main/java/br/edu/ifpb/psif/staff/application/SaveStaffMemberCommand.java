package br.edu.ifpb.psif.staff.application;

/**
 * Dados de uma pessoa da equipe para cadastrar ou editar, já sem espaços nas pontas. A senha provisória
 * do cadastro vai à parte, porque a edição não muda a senha.
 *
 * @param name nome da pessoa
 * @param jobTitle cargo, que não muda as permissões
 * @param email e-mail institucional
 */
public record SaveStaffMemberCommand(String name, String jobTitle, String email) {

    /**
     * Tira os espaços das pontas de nome, cargo e e-mail.
     */
    public SaveStaffMemberCommand {
        name = trim(name);
        jobTitle = trim(jobTitle);
        email = trim(email);
    }

    private static String trim(String value) {
        return value == null ? null : value.trim();
    }
}
