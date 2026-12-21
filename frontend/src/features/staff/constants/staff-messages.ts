export const STAFF_TITLE = "Equipe";
export const STAFF_LIST_CAPTION = "Lista da equipe";
export const STAFF_SEARCH_LABEL = "Buscar por nome ou e-mail";
export const STAFF_STATUS_FILTER_LABEL = "Situação";

export const CREATE_STAFF_MEMBER_LABEL = "Cadastrar pessoa";
export const EDIT_STAFF_MEMBER_LABEL = "Editar";
export const RESET_PASSWORD_LABEL = "Redefinir senha";
export const INACTIVATE_STAFF_MEMBER_LABEL = "Inativar";
export const REACTIVATE_STAFF_MEMBER_LABEL = "Reativar";
export const NEW_STAFF_MEMBER_TITLE = "Cadastrar pessoa";
export const EDIT_STAFF_MEMBER_TITLE = "Editar pessoa";
export const SAVE_LABEL = "Salvar";
export const CANCEL_LABEL = "Cancelar";
export const BACK_LABEL = "Voltar";

export const STAFF_FIELD_LABELS = {
  name: "Nome",
  jobTitle: "Cargo",
  email: "E-mail institucional",
  password: "Senha provisória",
} as const;

export const STAFF_STATUS_LABELS = {
  AWAITING_FIRST_ACCESS: "Aguardando primeiro acesso",
  ACTIVE: "Ativo",
  INACTIVE: "Inativo",
} as const;

export const STAFF_MEMBER_CREATED_MESSAGE =
  "Pessoa cadastrada. Repasse a senha provisória: ela aparece só desta vez.";
export const STAFF_MEMBER_UPDATED_MESSAGE = "Pessoa atualizada.";
export const PASSWORD_RESET_MESSAGE =
  "Senha redefinida. Repasse a nova senha provisória: ela aparece só desta vez.";
export const STAFF_MEMBER_INACTIVATED_MESSAGE = "Pessoa inativada.";
export const STAFF_MEMBER_REACTIVATED_MESSAGE = "Pessoa reativada.";

export function requiredFieldMessage(field: string): string {
  return `Preencha o campo ${field} para salvar a pessoa.`;
}

export const EMAIL_OUTSIDE_DOMAIN_MESSAGE =
  "Use um e-mail institucional com o domínio @ifpb.edu.br.";

/** Textos provisórios, iguais aos do backend; os limites de tamanho não estão na seção 9 do PRD. */
export const NAME_TOO_LONG_MESSAGE =
  "O nome pode ter até 150 caracteres. Reduza o nome e salve de novo.";
export const JOB_TITLE_TOO_LONG_MESSAGE =
  "O cargo pode ter até 100 caracteres. Reduza o cargo e salve de novo.";
export const EMAIL_TOO_LONG_MESSAGE =
  "O e-mail pode ter até 254 caracteres. Use outro e-mail e salve de novo.";

export function resetPasswordTitle(name: string): string {
  return `Redefinir a senha de ${name}?`;
}

export const RESET_PASSWORD_CONSEQUENCE =
  "A senha atual deixa de valer e ela precisa trocar a nova senha no próximo acesso.";

export function inactivateStaffMemberTitle(name: string): string {
  return `Inativar ${name}?`;
}

export const INACTIVATE_STAFF_MEMBER_CONSEQUENCE =
  "Ela perde o acesso ao sistema e tudo o que registrou é mantido.";

/** Texto provisório; a confirmação de reativar ainda não está na seção 9 do PRD. */
export function reactivateStaffMemberTitle(name: string): string {
  return `Reativar ${name}?`;
}

/** Texto provisório; a confirmação de reativar ainda não está na seção 9 do PRD. */
export const REACTIVATE_STAFF_MEMBER_CONSEQUENCE = "Ela volta a ter acesso ao sistema.";

export const STAFF_EMPTY_MESSAGE = "Nenhuma pessoa cadastrada.";
export const STAFF_FILTERED_EMPTY_MESSAGE = "Nenhuma pessoa encontrada com estes filtros.";
