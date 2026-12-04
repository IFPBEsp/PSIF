import "server-only";

import { cookies, headers } from "next/headers";

import type { UserIdentityResponse } from "@/generated/api/schemas";
import { authenticatedFetch } from "@/shared/lib/api/authenticated-fetch";
import { readSessionTokens } from "@/shared/lib/api/session-cookies";
import { PATHNAME_HEADER, SESSION_STATE_HEADER } from "@/shared/lib/api/session-headers";
import { sessionStateFromError } from "@/shared/lib/api/session-state";
import { toAuthenticatedUser, type CurrentSession } from "@/features/auth/types/session";

export async function getCurrentSession(): Promise<CurrentSession> {
  const requestHeaders = await headers();
  const forcedState = requestHeaders.get(SESSION_STATE_HEADER);

  if (forcedState === "access-disabled") {
    return { status: "access-disabled" };
  }

  if (forcedState === "session-ended") {
    return { status: "session-ended" };
  }

  const { accessToken } = readSessionTokens(await cookies());
  if (!accessToken) {
    return { status: "session-ended" };
  }

  try {
    const { data } = await authenticatedFetch<UserIdentityResponse>("/auth/me", {
      accessToken,
      cache: "no-store",
    });

    return { status: "authenticated", user: toAuthenticatedUser(data) };
  } catch (error) {
    return {
      status:
        sessionStateFromError(error) === "access-disabled" ? "access-disabled" : "session-ended",
    };
  }
}

export async function getCurrentPathname(): Promise<string> {
  return (await headers()).get(PATHNAME_HEADER) ?? "/";
}
