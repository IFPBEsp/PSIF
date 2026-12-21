"use server";

import { cookies } from "next/headers";

import { isUuid } from "@/features/files/lib/file-owner";
import { getRegisterStudentRecordPrintUrl } from "@/generated/api/perfil-do-aluno/perfil-do-aluno";
import type { StudentRecordPrintResponse } from "@/generated/api/schemas";
import { runAction, type ActionResult } from "@/shared/lib/api/action-result";
import type { ApiError } from "@/shared/lib/api/api-error";
import { authenticatedFetch } from "@/shared/lib/api/authenticated-fetch";
import { readSessionTokens, sessionCookies } from "@/shared/lib/api/session-cookies";

const STUDENT_NOT_FOUND_ERROR: ApiError = {
  type: "about:blank",
  title: "Não encontrado",
  status: 404,
  detail: "Aluno não encontrado.",
};

export async function registerRecordPrintAction(
  studentId: unknown,
): Promise<ActionResult<StudentRecordPrintResponse>> {
  return runAction(async () => {
    if (typeof studentId !== "string" || !isUuid(studentId)) {
      throw STUDENT_NOT_FOUND_ERROR;
    }

    const cookieStore = await cookies();
    const { data, tokens } = await authenticatedFetch<StudentRecordPrintResponse>(
      getRegisterStudentRecordPrintUrl(studentId),
      { method: "POST", ...readSessionTokens(cookieStore), cache: "no-store" },
    );

    for (const cookie of tokens ? sessionCookies(tokens) : []) {
      cookieStore.set(cookie.name, cookie.value, cookie.options);
    }

    return data;
  });
}
