import "server-only";

import { mapApiError } from "./api-error";
import { buildUrl, type BackendRequestOptions } from "./backend-client";

const DEFAULT_TIMEOUT_MS = 60_000;
const BAD_GATEWAY = 502;

export async function backendStream(
  path: string,
  options: BackendRequestOptions = {},
): Promise<Response> {
  const { timeoutMs = DEFAULT_TIMEOUT_MS, signal, headers, ...init } = options;
  const timeoutSignal = AbortSignal.timeout(timeoutMs);
  const requestHeaders = new Headers(headers);

  if (!requestHeaders.has("Accept")) {
    requestHeaders.set("Accept", "*/*");
  }

  const response = await fetch(buildUrl(path), {
    ...init,
    headers: requestHeaders,
    redirect: "manual",
    cache: "no-store",
    signal: signal ? AbortSignal.any([signal, timeoutSignal]) : timeoutSignal,
  });

  if (isRedirect(response.status)) {
    await response.body?.cancel();
    throw mapApiError(undefined, BAD_GATEWAY);
  }

  if (!response.ok) {
    throw mapApiError(await readProblem(response), response.status);
  }

  return response;
}

function isRedirect(status: number): boolean {
  return status >= 300 && status < 400;
}

async function readProblem(response: Response): Promise<unknown> {
  try {
    return await response.json();
  } catch {
    return undefined;
  }
}
