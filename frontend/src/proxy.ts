import { NextResponse, type NextRequest } from "next/server";

import {
  clearedSessionCookies,
  readSessionTokens,
  sessionCookies,
  type SessionCookie,
} from "@/shared/lib/api/session-cookies";
import { PATHNAME_HEADER, SESSION_STATE_HEADER } from "@/shared/lib/api/session-headers";
import { sessionStateFromError } from "@/shared/lib/api/session-state";
import { refreshSession } from "@/shared/lib/api/refresh-token";

const EXPIRATION_SKEW_SECONDS = 30;

export async function proxy(request: NextRequest) {
  const { accessToken, refreshToken } = readSessionTokens(request.cookies);
  const requestHeaders = new Headers(request.headers);
  requestHeaders.set(PATHNAME_HEADER, request.nextUrl.pathname);

  if (!refreshToken || (accessToken && !isExpired(accessToken))) {
    return NextResponse.next({ request: { headers: requestHeaders } });
  }

  try {
    const tokens = await refreshSession(refreshToken);
    const cookies = sessionCookies(tokens);

    requestHeaders.set("cookie", mergeCookieHeader(request, cookies));

    const response = NextResponse.next({ request: { headers: requestHeaders } });
    writeCookies(response, cookies);

    return response;
  } catch (error) {
    const state = sessionStateFromError(error);

    if (!state && !isUnauthorized(error)) {
      return NextResponse.next({ request: { headers: requestHeaders } });
    }

    if (state) {
      requestHeaders.set(SESSION_STATE_HEADER, state);
    }

    const cookies = clearedSessionCookies();
    requestHeaders.set("cookie", mergeCookieHeader(request, cookies));

    const response = NextResponse.next({ request: { headers: requestHeaders } });
    writeCookies(response, cookies);

    return response;
  }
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

function writeCookies(response: NextResponse, cookies: SessionCookie[]): void {
  for (const cookie of cookies) {
    response.cookies.set(cookie.name, cookie.value, cookie.options);
  }
}

function isUnauthorized(error: unknown): boolean {
  return (
    typeof error === "object" && error !== null && (error as { status?: unknown }).status === 401
  );
}
