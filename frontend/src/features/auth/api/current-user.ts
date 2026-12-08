import "server-only";

import { cookies, headers } from "next/headers";
import { cache } from "react";

import type { UserIdentityResponse } from "@/generated/api/schemas";
import { isUnauthorizedError } from "@/shared/lib/api/api-error";
import { authenticatedFetch } from "@/shared/lib/api/authenticated-fetch";
import { hadSession, readSessionTokens } from "@/shared/lib/api/session-cookies";
import {
  PATHNAME_HEADER,
  RETURN_TO_HEADER,
  SESSION_STATE_HEADER,
} from "@/shared/lib/api/session-headers";
import { sessionStateFromError } from "@/shared/lib/api/session-state";
import { toAuthenticatedUser, type CurrentSession } from "@/features/auth/types/session";

export const getCurrentSession = cache(async (): Promise<CurrentSession> => {
  const requestHeaders = await headers();
  const forcedState = requestHeaders.get(SESSION_STATE_HEADER);

  if (forcedState === "access-disabled") {
    return { status: "access-disabled" };
  }

  if (forcedState === "session-ended") {
    return { status: "session-ended" };
  }

  const cookieStore = await cookies();
  const { accessToken, refreshToken } = readSessionTokens(cookieStore);
  if (!accessToken) {
    return !refreshToken && !hadSession(cookieStore)
      ? { status: "unauthenticated" }
      : { status: "session-ended" };
  }

  try {
    const { data } = await authenticatedFetch<UserIdentityResponse>("/auth/me", {
      accessToken,
      cache: "no-store",
    });

    return { status: "authenticated", user: toAuthenticatedUser(data) };
  } catch (error) {
    const state = sessionStateFromError(error);

    if (state === "access-disabled") {
      return { status: "access-disabled" };
    }

    if (state === "session-ended") {
      return { status: "session-ended" };
    }

    if (isUnauthorizedError(error)) {
      return { status: "session-ended" };
    }

    throw error;
  }
});

export async function getCurrentPathname(): Promise<string> {
  return (await headers()).get(PATHNAME_HEADER) ?? "/";
}

export async function getCurrentReturnTo(): Promise<string> {
  const requestHeaders = await headers();

  return requestHeaders.get(RETURN_TO_HEADER) ?? requestHeaders.get(PATHNAME_HEADER) ?? "/";
}
