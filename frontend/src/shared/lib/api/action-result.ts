import { unstable_rethrow } from "next/navigation";

import { mapApiError, type ApiError } from "./api-error";

export type ActionResult<T = void> = { ok: true; data: T } | { ok: false; error: ApiError };

export function isApiError(value: unknown): value is ApiError {
  return (
    typeof value === "object" &&
    value !== null &&
    typeof (value as ApiError).status === "number" &&
    typeof (value as ApiError).title === "string" &&
    typeof (value as ApiError).detail === "string"
  );
}

export async function runAction<T>(operation: () => Promise<T>): Promise<ActionResult<T>> {
  try {
    return { ok: true, data: await operation() };
  } catch (error) {
    unstable_rethrow(error);

    return { ok: false, error: isApiError(error) ? error : mapApiError(undefined) };
  }
}
