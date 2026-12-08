"use server";

import { cookies } from "next/headers";
import { z } from "zod";

import { getCurrentSession } from "@/features/auth/api/current-user";
import { getGuardianStudentsContext } from "@/features/guardian-students/api/guardian-students";
import { findStudent } from "@/features/guardian-students/lib/resolve-selected-student";
import { selectedStudentCookie } from "@/features/guardian-students/lib/selected-student-cookie";
import type { ApiError } from "@/shared/lib/api/api-error";
import { runAction, type ActionResult } from "@/shared/lib/api/action-result";
import { ACCESS_DISABLED_TYPE, SESSION_ENDED_TYPE } from "@/shared/lib/api/session-state";

const studentIdSchema = z.string().trim().min(1);

const STUDENT_UNAVAILABLE_ERROR: ApiError = {
  type: "about:blank",
  title: "Aluno indisponível",
  status: 422,
  detail: "Este aluno não está mais disponível. Escolha outro aluno.",
};

export async function selectStudentAction(studentId: unknown): Promise<ActionResult> {
  return runAction(async () => {
    const parsed = studentIdSchema.safeParse(studentId);
    if (!parsed.success) {
      throw STUDENT_UNAVAILABLE_ERROR;
    }

    const session = await getCurrentSession();
    if (session.status === "access-disabled") {
      throw problem(401, "Acesso desativado", ACCESS_DISABLED_TYPE);
    }

    if (session.status !== "authenticated") {
      throw problem(401, "Sessão encerrada", SESSION_ENDED_TYPE);
    }

    const context = await getGuardianStudentsContext();
    if (!context) {
      throw problem(403, "Acesso negado");
    }

    const student = findStudent(context.students, parsed.data);
    if (!student) {
      throw STUDENT_UNAVAILABLE_ERROR;
    }

    const cookie = selectedStudentCookie({ userId: context.userId, studentId: student.id });
    (await cookies()).set(cookie.name, cookie.value, cookie.options);
  });
}

function problem(status: number, title: string, type = "about:blank"): ApiError {
  return { type, title, status, detail: title };
}
