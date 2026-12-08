import "server-only";

import type { SelectedStudentChoice } from "@/features/guardian-students/types/guardian-student.types";
import { safeReturnTo } from "@/shared/lib/api/return-to";
import {
  baseCookieOptions,
  REFRESH_TOKEN_MAX_AGE_SECONDS,
  type CookieReader,
  type SessionCookie,
} from "@/shared/lib/api/session-cookies";

const DEFAULT_SELECTED_STUDENT_COOKIE_NAME = "psif_selected_student";

export const SELECTED_STUDENT_MAX_AGE_SECONDS = 2 * REFRESH_TOKEN_MAX_AGE_SECONDS;

const VALUE_SEPARATOR = ".";

export function selectedStudentCookieName(): string {
  return (
    process.env.AUTH_SELECTED_STUDENT_COOKIE_NAME?.trim() || DEFAULT_SELECTED_STUDENT_COOKIE_NAME
  );
}

export function readSelectedStudentChoice(cookies: CookieReader): SelectedStudentChoice | null {
  const raw = cookies.get(selectedStudentCookieName())?.value;
  if (!raw) {
    return null;
  }

  const parts = raw.split(VALUE_SEPARATOR);
  const [userId, studentId] = parts;
  if (parts.length !== 2 || !userId || !studentId) {
    return null;
  }

  return { userId, studentId };
}

export function selectedStudentCookie(choice: SelectedStudentChoice): SessionCookie {
  return {
    name: selectedStudentCookieName(),
    value: `${choice.userId}${VALUE_SEPARATOR}${choice.studentId}`,
    options: { ...baseCookieOptions(), maxAge: SELECTED_STUDENT_MAX_AGE_SECONDS },
  };
}

export function clearedSelectedStudentCookie(): SessionCookie {
  return {
    name: selectedStudentCookieName(),
    value: "",
    options: { ...baseCookieOptions(), maxAge: 0 },
  };
}

export function renewedSelectedStudentCookie(cookies: CookieReader): SessionCookie | null {
  const choice = readSelectedStudentChoice(cookies);

  return choice ? selectedStudentCookie(choice) : null;
}

export function selectedStudentCookieOnLogin(next: unknown): SessionCookie | null {
  return safeReturnTo(next) ? null : clearedSelectedStudentCookie();
}
