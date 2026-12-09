import { NextResponse, type NextRequest } from "next/server";

import { isDevEnvironment } from "@/config/app.config";
import { selectedStudentCookieOnLogin } from "@/features/guardian-students/lib/selected-student-cookie";
import { backendFetch } from "@/shared/lib/api/backend-client";
import {
  applySessionCookies,
  invalidPayloadResponse,
  notFoundResponse,
  problemResponse,
  writeCookies,
} from "@/shared/lib/api/bff-response";
import type { BackendSession } from "@/shared/lib/api/session-cookies";
import { toSessionTokens } from "@/shared/lib/api/session-cookies";

export const dynamic = "force-dynamic";

type DevLoginBody = {
  userId?: unknown;
  next?: unknown;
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

async function readBody(request: NextRequest): Promise<DevLoginBody | null> {
  try {
    return (await request.json()) as DevLoginBody;
  } catch {
    return null;
  }
}
