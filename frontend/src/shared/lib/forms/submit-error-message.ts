import type { ApiError } from "@/shared/lib/api/api-error";

export const OFFLINE_MESSAGE = "Sem conexão com a internet. O que você digitou não foi perdido.";
export const UNEXPECTED_MESSAGE = "Algo deu errado. Tente de novo em alguns minutos.";
export const SESSION_ENDED_MESSAGE = "Sua sessão foi encerrada. Entre de novo para continuar.";
export const ACCESS_DENIED_MESSAGE = "Você não tem acesso a esta tela.";
export const NOT_FOUND_MESSAGE = "Não encontramos o que você procurou.";
export const UNAVAILABLE_MESSAGE = "Este item não está mais disponível.";
export const ACCESS_DISABLED_MESSAGE = "Seu acesso foi desativado. Procure a psicopedagoga.";

const SERVER_ERROR_STATUS = 500;

const STATUS_MESSAGES: Readonly<Record<number, string>> = {
  401: SESSION_ENDED_MESSAGE,
  403: ACCESS_DENIED_MESSAGE,
  404: NOT_FOUND_MESSAGE,
};

const NETWORK_ERROR_PATTERN = /failed to fetch|network|load failed|fetch failed/i;

export function isNetworkError(error: unknown): boolean {
  return error instanceof TypeError && NETWORK_ERROR_PATTERN.test(error.message);
}

export function isOfflineFailure(error: unknown, online: boolean): boolean {
  return !online || isNetworkError(error);
}

export function describeFailure(error: unknown, online: boolean): string {
  return isOfflineFailure(error, online) ? OFFLINE_MESSAGE : UNEXPECTED_MESSAGE;
}

export function isSystemError(error: ApiError): boolean {
  return error.status >= SERVER_ERROR_STATUS;
}

export function describeSubmitError(error: ApiError): string {
  if (isSystemError(error)) {
    return UNEXPECTED_MESSAGE;
  }

  return STATUS_MESSAGES[error.status] ?? error.detail;
}
