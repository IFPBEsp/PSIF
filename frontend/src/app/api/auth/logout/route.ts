import { NextResponse, type NextRequest } from "next/server";

import { clearedSelectedStudentCookie } from "@/features/guardian-students/lib/selected-student-cookie";
import { isUnauthorizedError } from "@/shared/lib/api/api-error";
import { backendFetch } from "@/shared/lib/api/backend-client";
import { clearSessionCookies, writeCookies } from "@/shared/lib/api/bff-response";
import { refreshSession } from "@/shared/lib/api/refresh-token";
import { clearedSessionHintCookie, readSessionTokens } from "@/shared/lib/api/session-cookies";

export const dynamic = "force-dynamic";

export async function POST(request: NextRequest) {
  const { accessToken, refreshToken } = readSessionTokens(request.cookies);

  await endBackendSessionRenewingExpiredAccess(accessToken, refreshToken).catch(
    keepClearingLocalCookies,
  );

  const response = clearSessionCookies(new NextResponse(null, { status: 204 }));

  return writeCookies(response, [clearedSelectedStudentCookie(), clearedSessionHintCookie()]);
}

function keepClearingLocalCookies(): void {}

async function endBackendSessionRenewingExpiredAccess(
  accessToken?: string,
  refreshToken?: string,
): Promise<void> {
  if (accessToken) {
    try {
      await logout(accessToken);
      return;
    } catch (error) {
      if (!refreshToken || !isUnauthorizedError(error)) {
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
