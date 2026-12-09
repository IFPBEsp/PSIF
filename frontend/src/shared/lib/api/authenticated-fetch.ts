import "server-only";

import { isUnauthorizedError } from "./api-error";
import { backendFetch, type BackendRequestOptions } from "./backend-client";
import { refreshSession } from "./refresh-token";
import type { SessionTokens } from "./session-cookies";
import { isSessionStateError } from "./session-state";

export type AuthenticatedFetchOptions = BackendRequestOptions & {
  accessToken?: string;
  refreshToken?: string;
};

export type AuthenticatedResult<T> = {
  data: T;
  tokens?: SessionTokens;
};

export async function authenticatedFetch<T>(
  path: string,
  options: AuthenticatedFetchOptions = {},
): Promise<AuthenticatedResult<T>> {
  const { accessToken, refreshToken, ...init } = options;

  return withSessionRefresh(
    (token) => backendFetch<T>(path, withAccessToken(init, token)),
    accessToken,
    refreshToken,
  );
}

export async function withSessionRefresh<T>(
  call: (accessToken: string | undefined) => Promise<T>,
  accessToken: string | undefined,
  refreshToken: string | undefined,
): Promise<AuthenticatedResult<T>> {
  try {
    return { data: await call(accessToken) };
  } catch (error) {
    if (!refreshToken || !shouldRefresh(error)) {
      throw error;
    }

    const tokens = await refreshSession(refreshToken);

    return { data: await call(tokens.accessToken), tokens };
  }
}

export function withAccessToken(
  init: BackendRequestOptions,
  accessToken: string | undefined,
): BackendRequestOptions {
  if (!accessToken) {
    return init;
  }

  const headers = new Headers(init.headers);
  headers.set("Authorization", `Bearer ${accessToken}`);

  return { ...init, headers };
}

function shouldRefresh(error: unknown): boolean {
  return isUnauthorizedError(error) && !isSessionStateError(error);
}
