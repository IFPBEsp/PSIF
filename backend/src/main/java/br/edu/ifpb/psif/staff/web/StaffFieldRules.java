package br.edu.ifpb.psif.staff.web;

/**
 * Limites e textos de validação dos campos da equipe (seção 9 da T23).
 * <p>
 * Os textos de limite de tamanho não estão no PRD e são provisórios.
 */
final class StaffFieldRules {

    static final int NAME_MAX = 150;
    static final int JOB_TITLE_MAX = 100;
    static final int EMAIL_MAX = 254;

    static final String NAME_REQUIRED = "Preencha o campo Nome para salvar a pessoa.";
    static final String JOB_TITLE_REQUIRED = "Preencha o campo Cargo para salvar a pessoa.";
    static final String EMAIL_REQUIRED = "Preencha o campo E-mail institucional para salvar a pessoa.";
    static final String PASSWORD_REQUIRED = "Preencha o campo Senha provisória para salvar a pessoa.";

    static final String NAME_TOO_LONG = "O nome pode ter até 150 caracteres. Reduza o nome e salve de novo.";
    static final String JOB_TITLE_TOO_LONG = "O cargo pode ter até 100 caracteres. Reduza o cargo e salve de novo.";
    static final String EMAIL_TOO_LONG = "O e-mail pode ter até 254 caracteres. Use outro e-mail e salve de novo.";

    private StaffFieldRules() {
    }
}
