import { NextResponse, type NextRequest } from "next/server";

import { isUuid } from "@/features/files/lib/file-owner";
import { getDeleteFileUrl } from "@/generated/api/arquivos/arquivos";
import { authenticatedFetch } from "@/shared/lib/api/authenticated-fetch";
import {
  notFoundResponse,
  sessionAwareProblemResponse,
  withRenewedCookies,
} from "@/shared/lib/api/bff-response";
import { readSessionTokens } from "@/shared/lib/api/session-cookies";

export const dynamic = "force-dynamic";

type RouteContext = { params: Promise<{ id: string }> };

export async function DELETE(request: NextRequest, { params }: RouteContext) {
  const { id } = await params;

  if (!isUuid(id)) {
    return notFoundResponse();
  }

  try {
    const result = await authenticatedFetch<void>(getDeleteFileUrl(id), {
      ...readSessionTokens(request.cookies),
      method: "DELETE",
      cache: "no-store",
    });

    return withRenewedCookies(new NextResponse(null, { status: 204 }), result.tokens);
  } catch (error) {
    return sessionAwareProblemResponse(error);
  }
}
