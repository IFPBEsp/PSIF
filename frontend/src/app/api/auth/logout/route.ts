import { NextResponse, type NextRequest } from "next/server";

import { backendFetch } from "@/shared/lib/api/backend-client";
import { clearSessionCookies } from "@/shared/lib/api/bff-response";
import { refreshSession } from "@/shared/lib/api/refresh-token";
import { readSessionTokens } from "@/shared/lib/api/session-cookies";

export const dynamic = "force-dynamic";

export async function POST(request: NextRequest) {
  const { accessToken, refreshToken } = readSessionTokens(request.cookies);

  try {
    await endBackendSession(accessToken, refreshToken);
  } catch {
    // O cookie local é limpo de qualquer forma.
  }

  return clearSessionCookies(new NextResponse(null, { status: 204 }));
}

/**
 * Encerra a sessão no backend mesmo quando o cookie de acesso já expirou: nesse caso renova com o
 * refresh token e repete o logout, em vez de deixar a sessão viva no servidor.
 */
async function endBackendSession(accessToken?: string, refreshToken?: string): Promise<void> {
  if (accessToken) {
    try {
      await logout(accessToken);
      return;
    } catch (error) {
      if (!refreshToken || !isUnauthorized(error)) {
        return;
      }
    }
  }

  if (!refreshToken) {
    return;
  }

  const tokens = await refreshSession(refreshToken);
  await logout(tokens.accessToken);
}

function logout(accessToken: string): Promise<void> {
  return backendFetch<void>("/auth/logout", {
    method: "POST",
    headers: { Authorization: `Bearer ${accessToken}` },
  });
}

function isUnauthorized(error: unknown): boolean {
  return (
    typeof error === "object" && error !== null && (error as { status?: unknown }).status === 401
  );
}
