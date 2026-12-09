import { NextResponse, type NextRequest } from "next/server";

import { selectedStudentCookieOnLogin } from "@/features/guardian-students/lib/selected-student-cookie";
import { backendFetch } from "@/shared/lib/api/backend-client";
import {
  applySessionCookies,
  invalidPayloadResponse,
  problemResponse,
  writeCookies,
} from "@/shared/lib/api/bff-response";
import type { BackendSession } from "@/shared/lib/api/session-cookies";
import { toSessionTokens } from "@/shared/lib/api/session-cookies";

export const dynamic = "force-dynamic";

type LoginBody = {
  email?: unknown;
  password?: unknown;
  next?: unknown;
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

    const response = applySessionCookies(
      new NextResponse(null, { status: 204 }),
      toSessionTokens(session),
    );
    const selectedStudentCookie = selectedStudentCookieOnLogin(body.next);

    return selectedStudentCookie ? writeCookies(response, [selectedStudentCookie]) : response;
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
