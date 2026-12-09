import type { ApiError } from "@/shared/lib/api/api-error";
import { isApiError, type ActionResult } from "@/shared/lib/api/action-result";
import {
  describeFailure,
  describeSubmitError,
  isSystemError,
} from "@/shared/lib/forms/submit-error-message";

export type SubmitFailure = {
  message: string;
  retryable: boolean;
};

export function failureFromApiError(error: ApiError, detail: string = error.detail): SubmitFailure {
  return {
    message: describeSubmitError({ ...error, detail }),
    retryable: isSystemError(error),
  };
}

export function failureFromException(error: unknown, online: boolean): SubmitFailure {
  if (isApiError(error)) {
    return failureFromApiError(error);
  }

  return { message: describeFailure(error, online), retryable: true };
}

export function isFailedActionResult(
  value: unknown,
): value is Extract<ActionResult<unknown>, { ok: false }> {
  return (
    typeof value === "object" &&
    value !== null &&
    (value as { ok?: unknown }).ok === false &&
    isApiError((value as { error?: unknown }).error)
  );
}
