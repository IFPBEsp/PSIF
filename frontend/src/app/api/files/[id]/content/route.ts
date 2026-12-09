import { NextResponse, type NextRequest } from "next/server";

import { isUuid } from "@/features/files/lib/file-owner";
import { getGetFileContentUrl } from "@/generated/api/arquivos/arquivos";
import { withAccessToken, withSessionRefresh } from "@/shared/lib/api/authenticated-fetch";
import { backendStream } from "@/shared/lib/api/backend-stream";
import {
  notFoundResponse,
  sessionAwareProblemResponse,
  withRenewedCookies,
} from "@/shared/lib/api/bff-response";
import { readSessionTokens } from "@/shared/lib/api/session-cookies";

export const dynamic = "force-dynamic";

const FORWARDED_HEADERS = [
  "content-type",
  "content-length",
  "content-disposition",
  "cache-control",
  "x-content-type-options",
] as const;

type RouteContext = { params: Promise<{ id: string }> };

export async function GET(request: NextRequest, { params }: RouteContext) {
  const { id } = await params;

  if (!isUuid(id)) {
    return notFoundResponse();
  }

  const { accessToken, refreshToken } = readSessionTokens(request.cookies);

  try {
    const result = await withSessionRefresh(
      (token) => backendStream(getGetFileContentUrl(id), withAccessToken({}, token)),
      accessToken,
      refreshToken,
    );

    const response = new NextResponse(result.data.body, {
      status: 200,
      headers: forwardedHeaders(result.data.headers),
    });

    return withRenewedCookies(response, result.tokens);
  } catch (error) {
    return sessionAwareProblemResponse(error);
  }
}

function forwardedHeaders(source: Headers): Headers {
  const headers = new Headers();

  for (const name of FORWARDED_HEADERS) {
    const value = source.get(name);

    if (value !== null) {
      headers.set(name, value);
    }
  }

  return headers;
}
