import { NextResponse } from "next/server";

import { isDevEnvironment } from "@/config/app.config";
import type { DevUserResponse } from "@/generated/api/schemas";
import { backendFetch } from "@/shared/lib/api/backend-client";
import { notFoundResponse, problemResponse } from "@/shared/lib/api/bff-response";

export const dynamic = "force-dynamic";

export async function GET() {
  if (!isDevEnvironment()) {
    return notFoundResponse();
  }

  try {
    return NextResponse.json(
      await backendFetch<DevUserResponse[]>("/auth/dev-users", { cache: "no-store" }),
    );
  } catch (error) {
    return problemResponse(error);
  }
}
