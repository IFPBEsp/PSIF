import { NextResponse, type NextRequest } from "next/server";

import {
  applySessionCookies,
  clearSessionCookies,
  problemResponse,
} from "@/shared/lib/api/bff-response";
import { refreshSession } from "@/shared/lib/api/refresh-token";
import { readSessionTokens } from "@/shared/lib/api/session-cookies";
import { SESSION_ENDED_TYPE } from "@/shared/lib/api/session-state";

export const dynamic = "force-dynamic";

export async function POST(request: NextRequest) {
  const { refreshToken } = readSessionTokens(request.cookies);

  if (!refreshToken) {
    return clearSessionCookies(
      problemResponse({
        type: SESSION_ENDED_TYPE,
        title: "Sessão encerrada",
        status: 401,
        detail: "Sua sessão foi encerrada. Entre de novo para continuar.",
      }),
    );
  }

  try {
    const tokens = await refreshSession(refreshToken);

    return applySessionCookies(new NextResponse(null, { status: 204 }), tokens);
  } catch (error) {
    return clearSessionCookies(problemResponse(error));
  }
}
