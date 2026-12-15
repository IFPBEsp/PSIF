import { NextResponse, type NextRequest } from "next/server";

import { MAX_UPLOAD_BYTES, UPLOAD_TOO_LARGE_MESSAGE } from "@/features/files/constants/file-rules";
import { parseFileOwner } from "@/features/files/lib/file-owner";
import { getListFilesUrl, getUploadFileUrl } from "@/generated/api/arquivos/arquivos";
import type { FileResponse } from "@/generated/api/schemas";
import { authenticatedFetch } from "@/shared/lib/api/authenticated-fetch";
import {
  invalidPayloadResponse,
  problemResponse,
  sessionAwareProblemResponse,
  withRenewedCookies,
} from "@/shared/lib/api/bff-response";
import { readSessionTokens } from "@/shared/lib/api/session-cookies";

export const dynamic = "force-dynamic";

const UPLOAD_TIMEOUT_MS = 60_000;
const MULTIPART_OVERHEAD_BYTES = 64 * 1024;

export async function GET(request: NextRequest) {
  const owner = parseFileOwner(request.nextUrl.searchParams);

  if (!owner) {
    return invalidPayloadResponse();
  }

  try {
    const result = await authenticatedFetch<FileResponse[]>(getListFilesUrl(owner), {
      ...readSessionTokens(request.cookies),
      cache: "no-store",
    });

    return withRenewedCookies(NextResponse.json(result.data), result.tokens);
  } catch (error) {
    return sessionAwareProblemResponse(error);
  }
}

export async function POST(request: NextRequest) {
  const owner = parseFileOwner(request.nextUrl.searchParams);

  if (!owner) {
    return invalidPayloadResponse();
  }

  if (declaredLength(request) > MAX_UPLOAD_BYTES + MULTIPART_OVERHEAD_BYTES) {
    return tooLargeResponse();
  }

  const file = await readFile(request);

  if (!file) {
    return invalidPayloadResponse("Escolha um arquivo para enviar.");
  }

  if (file.size > MAX_UPLOAD_BYTES) {
    return tooLargeResponse();
  }

  const body = new FormData();
  body.append("file", file, file.name);

  try {
    const result = await authenticatedFetch<FileResponse>(getUploadFileUrl(owner), {
      ...readSessionTokens(request.cookies),
      method: "POST",
      body,
      cache: "no-store",
      timeoutMs: UPLOAD_TIMEOUT_MS,
    });

    return withRenewedCookies(NextResponse.json(result.data, { status: 201 }), result.tokens);
  } catch (error) {
    return sessionAwareProblemResponse(error);
  }
}

function declaredLength(request: NextRequest): number {
  const value = Number(request.headers.get("content-length"));

  return Number.isFinite(value) ? value : 0;
}

async function readFile(request: NextRequest): Promise<File | null> {
  try {
    const value = (await request.formData()).get("file");

    return value instanceof File ? value : null;
  } catch {
    return null;
  }
}

function tooLargeResponse(): NextResponse {
  return problemResponse({
    type: "about:blank",
    title: "Arquivo muito grande",
    status: 413,
    detail: UPLOAD_TOO_LARGE_MESSAGE,
  });
}
