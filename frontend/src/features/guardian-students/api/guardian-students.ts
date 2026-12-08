import "server-only";

import { cookies } from "next/headers";
import { cache } from "react";

import { getCurrentSession } from "@/features/auth/api/current-user";
import { GUARDIAN_ROLE } from "@/features/guardian-students/constants/guardian-student.constants";
import { resolveSelectedStudent } from "@/features/guardian-students/lib/resolve-selected-student";
import { readSelectedStudentChoice } from "@/features/guardian-students/lib/selected-student-cookie";
import {
  toGuardianStudent,
  type GuardianStudent,
  type GuardianStudentsContext,
} from "@/features/guardian-students/types/guardian-student.types";
import { getListMyStudentsUrl } from "@/generated/api/alunos-do-responsavel/alunos-do-responsavel";
import type { GuardianStudentResponse } from "@/generated/api/schemas";
import { authenticatedFetch } from "@/shared/lib/api/authenticated-fetch";
import { readSessionTokens } from "@/shared/lib/api/session-cookies";

export const getGuardianStudentsContext = cache(
  async (): Promise<GuardianStudentsContext | null> => {
    const session = await getCurrentSession();
    if (session.status !== "authenticated" || session.user.role !== GUARDIAN_ROLE) {
      return null;
    }

    const cookieStore = await cookies();
    const students = await listGuardianStudents(readSessionTokens(cookieStore).accessToken);
    const selected = resolveSelectedStudent(
      students,
      readSelectedStudentChoice(cookieStore),
      session.user.id,
    );

    return { userId: session.user.id, students, selected };
  },
);

export async function getSelectedStudent(): Promise<GuardianStudent | null> {
  return (await getGuardianStudentsContext())?.selected ?? null;
}

async function listGuardianStudents(accessToken: string | undefined): Promise<GuardianStudent[]> {
  const { data } = await authenticatedFetch<GuardianStudentResponse[]>(getListMyStudentsUrl(), {
    accessToken,
    cache: "no-store",
  });

  return data.map(toGuardianStudent);
}
