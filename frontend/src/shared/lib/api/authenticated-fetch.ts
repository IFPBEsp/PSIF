import "server-only";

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

  try {
    return { data: await backendFetch<T>(path, withAccessToken(init, accessToken)) };
  } catch (error) {
    if (!refreshToken || !shouldRefresh(error)) {
      throw error;
    }

    const tokens = await refreshSession(refreshToken);

    return {
      data: await backendFetch<T>(path, withAccessToken(init, tokens.accessToken)),
      tokens,
    };
  }
}

function shouldRefresh(error: unknown): boolean {
  return isUnauthorized(error) && !isSessionStateError(error);
}

function isUnauthorized(error: unknown): boolean {
  return (
    typeof error === "object" && error !== null && (error as { status?: unknown }).status === 401
  );
}

function withAccessToken(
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
