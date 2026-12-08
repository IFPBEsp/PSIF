import { NextResponse, type NextRequest } from "next/server";

import { renewedSelectedStudentCookie } from "@/features/guardian-students/lib/selected-student-cookie";
import { isUnauthorizedError } from "@/shared/lib/api/api-error";
import { writeCookies } from "@/shared/lib/api/bff-response";
import {
  clearedSessionCookies,
  readSessionTokens,
  sessionCookies,
  type SessionCookie,
} from "@/shared/lib/api/session-cookies";
import {
  PATHNAME_HEADER,
  RETURN_TO_HEADER,
  SESSION_STATE_HEADER,
} from "@/shared/lib/api/session-headers";
import { sessionStateFromError } from "@/shared/lib/api/session-state";
import { refreshSession } from "@/shared/lib/api/refresh-token";
import { buildReturnTo } from "@/shared/lib/api/return-to";

const EXPIRATION_SKEW_SECONDS = 30;

export async function proxy(request: NextRequest) {
  const { accessToken, refreshToken } = readSessionTokens(request.cookies);
  const requestHeaders = new Headers(request.headers);
  requestHeaders.delete(SESSION_STATE_HEADER);
  requestHeaders.set(PATHNAME_HEADER, request.nextUrl.pathname);
  requestHeaders.set(
    RETURN_TO_HEADER,
    buildReturnTo(request.nextUrl.pathname, request.nextUrl.search),
  );

  if (!refreshToken || (accessToken && !isExpired(accessToken))) {
    return NextResponse.next({ request: { headers: requestHeaders } });
  }

  try {
    const tokens = await refreshSession(refreshToken);
    const selectedStudent = renewedSelectedStudentCookie(request.cookies);
    const cookies = selectedStudent
      ? [...sessionCookies(tokens), selectedStudent]
      : sessionCookies(tokens);

    requestHeaders.set("cookie", mergeCookieHeader(request, cookies));

    const response = NextResponse.next({ request: { headers: requestHeaders } });
    writeCookies(response, cookies);

    return response;
  } catch (error) {
    const state = sessionStateFromError(error);

    if (!state && !isUnauthorizedError(error)) {
      return NextResponse.next({ request: { headers: requestHeaders } });
    }

    if (state === "access-disabled") {
      return endSession(request, requestHeaders, state);
    }

    requestHeaders.set(SESSION_STATE_HEADER, state ?? "session-ended");

    return NextResponse.next({ request: { headers: requestHeaders } });
  }
}

function endSession(request: NextRequest, requestHeaders: Headers, state: string): NextResponse {
  const cleared = clearedSessionCookies();

  requestHeaders.set("cookie", mergeCookieHeader(request, cleared));
  requestHeaders.set(SESSION_STATE_HEADER, state);

  const response = NextResponse.next({ request: { headers: requestHeaders } });
  writeCookies(response, cleared);

  return response;
}

export const config = {
  matcher: ["/((?!api|_next/static|_next/image|favicon.ico|.*\\..*).*)"],
};

function isExpired(token: string, nowSeconds = Date.now() / 1000): boolean {
  const payload = decodePayload(token);
  if (!payload || typeof payload.exp !== "number") {
    return true;
  }

  return payload.exp - EXPIRATION_SKEW_SECONDS <= nowSeconds;
}

function decodePayload(token: string): { exp?: number } | null {
  const [, payload] = token.split(".");
  if (!payload) {
    return null;
  }

  try {
    const normalized = payload.replace(/-/g, "+").replace(/_/g, "/");
    const padded = normalized.padEnd(Math.ceil(normalized.length / 4) * 4, "=");

    return JSON.parse(atob(padded)) as { exp?: number };
  } catch {
    return null;
  }
}

function mergeCookieHeader(request: NextRequest, cookies: SessionCookie[]): string {
  const merged = new Map<string, string>();

  for (const [name, cookie] of request.cookies) {
    merged.set(name, cookie.value);
  }

  for (const cookie of cookies) {
    if (cookie.value.length === 0) {
      merged.delete(cookie.name);
    } else {
      merged.set(cookie.name, cookie.value);
    }
  }

  return Array.from(merged, ([name, value]) => `${name}=${value}`).join("; ");
}
