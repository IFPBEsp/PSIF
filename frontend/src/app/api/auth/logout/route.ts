import { NextResponse, type NextRequest } from "next/server";

import { backendFetch } from "@/shared/lib/api/backend-client";
import { clearSessionCookies } from "@/shared/lib/api/bff-response";
import { readSessionTokens } from "@/shared/lib/api/session-cookies";

export const dynamic = "force-dynamic";

export async function POST(request: NextRequest) {
  const { accessToken } = readSessionTokens(request.cookies);

  if (accessToken) {
    await backendFetch<void>("/auth/logout", {
      method: "POST",
      headers: { Authorization: `Bearer ${accessToken}` },
    }).catch(() => undefined);
  }

  return clearSessionCookies(new NextResponse(null, { status: 204 }));
}
