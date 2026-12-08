import "server-only";

import { backendFetch } from "./backend-client";
import type { BackendSession, SessionTokens } from "./session-cookies";
import { toSessionTokens } from "./session-cookies";

const inFlightRefreshes = new Map<string, Promise<SessionTokens>>();

/**
 * Renova a sessão no backend. Renovações simultâneas do mesmo refresh token neste processo
 * reaproveitam a mesma requisição; entre processos, o backend tolera o token anterior por alguns
 * segundos, então a corrida não derruba a sessão.
 */
export function refreshSession(refreshToken: string): Promise<SessionTokens> {
  const running = inFlightRefreshes.get(refreshToken);
  if (running) {
    return running;
  }

  const request = backendFetch<BackendSession>("/auth/refresh", {
    method: "POST",
    body: JSON.stringify({ refreshToken }),
  })
    .then(toSessionTokens)
    .finally(() => {
      inFlightRefreshes.delete(refreshToken);
    });

  inFlightRefreshes.set(refreshToken, request);

  return request;
}
