import {
  ACCESS_DENIED_MESSAGE,
  ACCESS_DISABLED_MESSAGE,
  NOT_FOUND_MESSAGE,
  OFFLINE_MESSAGE,
  SESSION_ENDED_MESSAGE,
  UNAVAILABLE_MESSAGE,
  UNEXPECTED_MESSAGE,
} from "@/shared/lib/forms/submit-error-message";

export type SystemStateContent = {
  title: string;
  message: string;
};

export const systemStates = {
  notFound: { title: "Não encontrado", message: NOT_FOUND_MESSAGE },
  accessDenied: { title: "Acesso negado", message: ACCESS_DENIED_MESSAGE },
  unavailable: { title: "Item indisponível", message: UNAVAILABLE_MESSAGE },
  sessionEnded: { title: "Sessão encerrada", message: SESSION_ENDED_MESSAGE },
  accessDisabled: { title: "Acesso desativado", message: ACCESS_DISABLED_MESSAGE },
  offline: { title: "Sem conexão", message: OFFLINE_MESSAGE },
  unexpected: { title: "Erro inesperado", message: UNEXPECTED_MESSAGE },
} as const satisfies Record<string, SystemStateContent>;

export const HOME_LABEL = "Voltar ao Início";
export const RETRY_LABEL = "Tentar de novo";
export const LOGIN_LABEL = "Entrar";
