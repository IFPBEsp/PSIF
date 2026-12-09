import type { ApiError } from "./api-error";

export const SESSION_ENDED_TYPE = "urn:psif:auth:session-ended";

export const ACCESS_DISABLED_TYPE = "urn:psif:auth:account-disabled";

export const FIRST_ACCESS_REQUIRED_TYPE = "urn:psif:auth:first-access-required";

export type SessionState = "session-ended" | "access-disabled" | "first-access-required";

export function sessionStateFromError(error: unknown): SessionState | null {
  if (!isApiError(error)) {
    return null;
  }

  switch (error.type) {
    case SESSION_ENDED_TYPE:
      return "session-ended";
    case ACCESS_DISABLED_TYPE:
      return "access-disabled";
    case FIRST_ACCESS_REQUIRED_TYPE:
      return "first-access-required";
    default:
      return null;
  }
}

export function endsSession(error: unknown): boolean {
  const state = sessionStateFromError(error);

  return state === "session-ended" || state === "access-disabled";
}

export function isSessionStateError(error: unknown): boolean {
  return sessionStateFromError(error) !== null;
}

function isApiError(value: unknown): value is ApiError {
  return (
    typeof value === "object" &&
    value !== null &&
    typeof (value as { type?: unknown }).type === "string" &&
    typeof (value as { status?: unknown }).status === "number"
  );
}
