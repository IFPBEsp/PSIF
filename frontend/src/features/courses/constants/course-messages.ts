export const COURSES_TITLE = "Cursos";
export const COURSES_LIST_CAPTION = "Lista de cursos";
export const COURSES_SEARCH_LABEL = "Buscar por sigla ou nome";
export const COURSES_STATUS_FILTER_LABEL = "Situação";

export const CREATE_COURSE_LABEL = "Cadastrar curso";
export const EDIT_COURSE_LABEL = "Editar";
export const INACTIVATE_COURSE_LABEL = "Inativar";
export const REACTIVATE_COURSE_LABEL = "Reativar";
export const NEW_COURSE_TITLE = "Cadastrar curso";
export const EDIT_COURSE_TITLE = "Editar curso";
export const SAVE_LABEL = "Salvar";
export const CANCEL_LABEL = "Cancelar";
export const BACK_LABEL = "Voltar";

export const COURSE_FIELD_LABELS = {
  code: "Sigla",
  name: "Nome",
  seriesCount: "Número de séries",
} as const;

export const COURSE_STATUS_LABELS = {
  ACTIVE: "Ativo",
  INACTIVE: "Inativo",
} as const;

export const COURSE_CREATED_MESSAGE = "Curso cadastrado.";
export const COURSE_UPDATED_MESSAGE = "Curso atualizado.";
export const COURSE_INACTIVATED_MESSAGE = "Curso inativado.";
export const COURSE_REACTIVATED_MESSAGE = "Curso reativado.";

export function requiredFieldMessage(field: string): string {
  return `Preencha o campo ${field} para salvar o curso.`;
}

export const CODE_TOO_LONG_MESSAGE =
  "A sigla pode ter até 10 caracteres. Reduza a sigla e salve de novo.";
export const SERIES_COUNT_RANGE_MESSAGE =
  "O número de séries deve ser de 1 a 4. Corrija e salve de novo.";

/** Texto provisório, igual ao do backend; ainda não está na seção 9 do PRD. */
export const NAME_TOO_LONG_MESSAGE =
  "O nome pode ter até 150 caracteres. Reduza o nome e salve de novo.";

export function inactivateCourseTitle(code: string): string {
  return `Inativar o curso ${code}?`;
}

export const INACTIVATE_COURSE_CONSEQUENCE =
  "Ele deixa de aparecer para novas turmas e o histórico é mantido.";

/** Texto provisório; a confirmação de reativar ainda não está na seção 9 do PRD. */
export function reactivateCourseTitle(code: string): string {
  return `Reativar o curso ${code}?`;
}

/** Texto provisório; a confirmação de reativar ainda não está na seção 9 do PRD. */
export const REACTIVATE_COURSE_CONSEQUENCE = "Ele volta a aparecer para novas turmas.";

export const COURSES_EMPTY_MESSAGE = "Nenhum curso cadastrado.";
export const COURSES_FILTERED_EMPTY_MESSAGE = "Nenhum curso encontrado com estes filtros.";
