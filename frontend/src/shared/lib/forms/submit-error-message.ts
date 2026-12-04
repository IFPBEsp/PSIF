import type { ApiError } from "@/shared/lib/api/api-error";

export const OFFLINE_MESSAGE = "Sem conexão com a internet. O que você digitou não foi perdido.";
export const UNEXPECTED_MESSAGE = "Algo deu errado. Tente de novo em alguns minutos.";
export const SESSION_ENDED_MESSAGE = "Sua sessão foi encerrada. Entre de novo para continuar.";
export const ACCESS_DENIED_MESSAGE = "Você não tem acesso a esta tela.";
export const NOT_FOUND_MESSAGE = "Não encontramos o que você procurou.";

const SERVER_ERROR_STATUS = 500;

const STATUS_MESSAGES: Readonly<Record<number, string>> = {
  401: SESSION_ENDED_MESSAGE,
  403: ACCESS_DENIED_MESSAGE,
  404: NOT_FOUND_MESSAGE,
};

export function describeSubmitError(error: ApiError): string {
  if (error.status >= SERVER_ERROR_STATUS) {
    return UNEXPECTED_MESSAGE;
  }

  return STATUS_MESSAGES[error.status] ?? error.detail;
}
