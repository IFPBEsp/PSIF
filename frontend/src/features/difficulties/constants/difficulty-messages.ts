import type { DifficultyType } from "@/features/difficulties/types/difficulty.types";

export const DIFFICULTIES_TITLE = "Dificuldades";
export const NEW_DIFFICULTY_TITLE = "Cadastrar dificuldade";
export const EDIT_DIFFICULTY_TITLE = "Editar dificuldade";
export const CREATE_DIFFICULTY_LABEL = "Cadastrar dificuldade";
export const SAVE_LABEL = "Salvar";
export const CANCEL_LABEL = "Cancelar";
export const BACK_LABEL = "Voltar para Dificuldades";

export const DIFFICULTIES_LIST_CAPTION = "Lista de dificuldades";
export const DIFFICULTIES_SEARCH_LABEL = "Buscar por nome";
export const DIFFICULTIES_TYPE_FILTER_LABEL = "Tipo";
export const DIFFICULTIES_STATUS_FILTER_LABEL = "Situação";

export const DIFFICULTY_CREATED_MESSAGE = "Dificuldade cadastrada";
export const DIFFICULTY_UPDATED_MESSAGE = "Dificuldade atualizada.";
export const DIFFICULTY_INACTIVATED_MESSAGE = "Dificuldade inativada.";
export const DIFFICULTY_REACTIVATED_MESSAGE = "Dificuldade reativada.";

export const DIFFICULTIES_EMPTY_MESSAGE = "Nenhuma dificuldade cadastrada.";
export const DIFFICULTIES_FILTERED_EMPTY_MESSAGE =
  "Nenhuma dificuldade encontrada com estes filtros.";

export const DIFFICULTY_INACTIVATE_TITLE = "Inativar dificuldade?";
export const DIFFICULTY_INACTIVATE_CONFIRM_LABEL = "Inativar";
export const DIFFICULTY_INACTIVATE_PENDING_LABEL = "Inativando…";

export const DIFFICULTY_REACTIVATE_TITLE = "Reativar dificuldade?";
export const DIFFICULTY_REACTIVATE_CONFIRM_LABEL = "Reativar";
export const DIFFICULTY_REACTIVATE_PENDING_LABEL = "Reativando…";

export const DIFFICULTY_UNSAVED_CHANGES_MESSAGE =
  "Você tem alterações não salvas. Se sair agora, elas serão perdidas.";

export const DIFFICULTY_FIELD_LABELS = {
  name: "Nome",
  type: "Tipo",
  description: "O que é",
  characteristics: "Características",
  moreInfo: "Mais informações",
} as const;

export const DIFFICULTY_COLUMN_HEADERS = {
  name: "Nome",
  type: "Tipo",
  activeStudentCount: "Alunos vinculados",
  status: "Situação",
  actions: "Ações",
} as const;

export const DIFFICULTY_TYPE_LABELS: Readonly<Record<DifficultyType, string>> = {
  DISABILITY: "Deficiência",
  DISORDER: "Transtorno",
  LEARNING_DIFFICULTY: "Dificuldade de aprendizagem",
  OTHER: "Outro",
};

export const DIFFICULTY_STATUS_LABELS = {
  ACTIVE: "Ativo",
  INACTIVE: "Inativo",
} as const;

export const DIFFICULTY_REQUIRED_MESSAGES = {
  name: "Preencha o campo Nome para salvar a dificuldade.",
  type: "Preencha o campo Tipo para salvar a dificuldade.",
  description: "Preencha o campo O que é para salvar a dificuldade.",
} as const;

export const DIFFICULTY_MAX_LENGTH_MESSAGES = {
  name: "O nome pode ter até 150 caracteres. Reduza o nome e salve de novo.",
  description: "O campo O que é pode ter até 300 caracteres. Reduza o texto e salve de novo.",
  characteristics:
    "O campo Características pode ter até 2000 caracteres. Reduza o texto e salve de novo.",
  moreInfo:
    "O campo Mais informações pode ter até 2000 caracteres. Reduza o texto e salve de novo.",
} as const;

export function difficultyTypeLabel(type: DifficultyType): string {
  return DIFFICULTY_TYPE_LABELS[type];
}

export function inactivateDifficultyConsequence(name: string): string {
  return `Inativar a dificuldade ${name}? Ela deixa de aparecer para novos vínculos e continua nos alunos que já a têm.`;
}

export function reactivateDifficultyConsequence(name: string): string {
  return `Reativar a dificuldade ${name}? Ela volta para Ativo e aparece para novos vínculos.`;
}
