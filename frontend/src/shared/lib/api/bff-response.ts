import "server-only";

import { NextResponse } from "next/server";

import { mapApiError } from "./api-error";
import type { SessionCookie, SessionTokens } from "./session-cookies";
import { clearedSessionCookies, sessionCookies } from "./session-cookies";
import { isSessionStateError } from "./session-state";

export function applySessionCookies<T extends NextResponse>(response: T, tokens: SessionTokens): T {
  return writeCookies(response, sessionCookies(tokens));
}

export function clearSessionCookies<T extends NextResponse>(response: T): T {
  return writeCookies(response, clearedSessionCookies());
}

export function problemResponse(error: unknown): NextResponse {
  const problem = mapApiError(error);

  return NextResponse.json(problem, {
    status: problem.status,
    headers: { "Content-Type": "application/problem+json" },
  });
}

export function sessionAwareProblemResponse(error: unknown): NextResponse {
  const response = problemResponse(error);

  return isSessionStateError(error) || response.status === 401
    ? clearSessionCookies(response)
    : response;
}

export function withRenewedCookies<T extends NextResponse>(
  response: T,
  tokens: SessionTokens | undefined,
): T {
  return tokens ? applySessionCookies(response, tokens) : response;
}

export function invalidPayloadResponse(detail = "Dados inválidos."): NextResponse {
  return problemResponse({
    type: "about:blank",
    title: "Dados inválidos",
    status: 400,
    detail,
  });
}

export function notFoundResponse(): NextResponse {
  return new NextResponse(null, { status: 404 });
}

export function writeCookies<T extends NextResponse>(response: T, cookies: SessionCookie[]): T {
  for (const cookie of cookies) {
    response.cookies.set(cookie.name, cookie.value, cookie.options);
  }

  return response;
}
