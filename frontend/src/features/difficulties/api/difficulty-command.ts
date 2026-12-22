import "server-only";

import { cookies } from "next/headers";

import type { ApiError } from "@/shared/lib/api/api-error";
import {
  authenticatedFetch,
  type AuthenticatedFetchOptions,
} from "@/shared/lib/api/authenticated-fetch";
import { readSessionTokens, sessionCookies } from "@/shared/lib/api/session-cookies";

export const DIFFICULTY_NOT_FOUND_ERROR: ApiError = {
  type: "about:blank",
  title: "Dificuldade não encontrada",
  status: 404,
  detail: "Dificuldade não encontrada.",
};

export async function sendDifficultyCommand<T>(
  path: string,
  options: AuthenticatedFetchOptions,
): Promise<T> {
  const cookieStore = await cookies();
  const result = await authenticatedFetch<T>(path, {
    ...readSessionTokens(cookieStore),
    ...options,
    cache: "no-store",
  });

  if (result.tokens) {
    for (const cookie of sessionCookies(result.tokens)) {
      cookieStore.set(cookie.name, cookie.value, cookie.options);
    }
  }

  return result.data;
}
