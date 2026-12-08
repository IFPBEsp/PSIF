import { NextResponse, type NextRequest } from "next/server";

import type { UserIdentityResponse } from "@/generated/api/schemas";
import { authenticatedFetch } from "@/shared/lib/api/authenticated-fetch";
import {
  applySessionCookies,
  clearSessionCookies,
  problemResponse,
} from "@/shared/lib/api/bff-response";
import { readSessionTokens } from "@/shared/lib/api/session-cookies";
import { isSessionStateError } from "@/shared/lib/api/session-state";

export const dynamic = "force-dynamic";

export async function GET(request: NextRequest) {
  const { accessToken, refreshToken } = readSessionTokens(request.cookies);

  try {
    const result = await authenticatedFetch<UserIdentityResponse>("/auth/me", {
      accessToken,
      refreshToken,
      cache: "no-store",
    });

    const response = NextResponse.json(result.data);

    return result.tokens ? applySessionCookies(response, result.tokens) : response;
  } catch (error) {
    const response = problemResponse(error);

    return isSessionStateError(error) || response.status === 401
      ? clearSessionCookies(response)
      : response;
  }
}
