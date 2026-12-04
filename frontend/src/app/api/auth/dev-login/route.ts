import { NextResponse, type NextRequest } from "next/server";

import { isDevEnvironment } from "@/config/app.config";
import { backendFetch } from "@/shared/lib/api/backend-client";
import {
  applySessionCookies,
  invalidPayloadResponse,
  notFoundResponse,
  problemResponse,
} from "@/shared/lib/api/bff-response";
import { toSessionTokens } from "@/shared/lib/api/session-cookies";

export const dynamic = "force-dynamic";

type DevLoginBody = {
  userId?: unknown;
};

type BackendSession = {
  accessToken?: string;
  refreshToken?: string;
};

export async function POST(request: NextRequest) {
  if (!isDevEnvironment()) {
    return notFoundResponse();
  }

  const body = await readBody(request);
  if (!body || typeof body.userId !== "string") {
    return invalidPayloadResponse("Informe a conta.");
  }

  try {
    const session = await backendFetch<BackendSession>("/auth/dev-login", {
      method: "POST",
      body: JSON.stringify({ userId: body.userId }),
    });

    return applySessionCookies(new NextResponse(null, { status: 204 }), toSessionTokens(session));
  } catch (error) {
    return problemResponse(error);
  }
}

async function readBody(request: NextRequest): Promise<DevLoginBody | null> {
  try {
    return (await request.json()) as DevLoginBody;
  } catch {
    return null;
  }
}
