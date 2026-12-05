import { NextResponse, type NextRequest } from "next/server";

import { backendFetch } from "@/shared/lib/api/backend-client";
import {
  applySessionCookies,
  invalidPayloadResponse,
  problemResponse,
} from "@/shared/lib/api/bff-response";
import { toSessionTokens } from "@/shared/lib/api/session-cookies";

export const dynamic = "force-dynamic";

type LoginBody = {
  email?: unknown;
  password?: unknown;
};

type BackendSession = {
  accessToken?: string;
  refreshToken?: string;
};

export async function POST(request: NextRequest) {
  const body = await readBody(request);
  if (!body || typeof body.email !== "string" || typeof body.password !== "string") {
    return invalidPayloadResponse("Informe e-mail e senha.");
  }

  try {
    const session = await backendFetch<BackendSession>("/auth/login", {
      method: "POST",
      body: JSON.stringify({ email: body.email, password: body.password }),
    });

    return applySessionCookies(new NextResponse(null, { status: 204 }), toSessionTokens(session));
  } catch (error) {
    return problemResponse(error);
  }
}

async function readBody(request: NextRequest): Promise<LoginBody | null> {
  try {
    return (await request.json()) as LoginBody;
  } catch {
    return null;
  }
}
