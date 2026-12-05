import "server-only";

import { backendFetch } from "./backend-client";
import type { SessionTokens } from "./session-cookies";
import { toSessionTokens } from "./session-cookies";

const inFlightRefreshes = new Map<string, Promise<SessionTokens>>();

export function refreshSession(refreshToken: string): Promise<SessionTokens> {
  const running = inFlightRefreshes.get(refreshToken);
  if (running) {
    return running;
  }

  const request = backendFetch<{ accessToken?: string; refreshToken?: string }>("/auth/refresh", {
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
