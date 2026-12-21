import "server-only";

import { notFound, redirect } from "next/navigation";

import type { AuthenticatedUser } from "@/features/auth/types/session";
import { getSelectedStudent } from "@/features/guardian-students/api/guardian-students";
import {
  GUARDIAN_ROLE,
  STUDENT_CHOICE_PATH,
} from "@/features/guardian-students/constants/guardian-student.constants";
import {
  getOwnStudentProfile,
  getStudentProfile,
} from "@/features/student-profile/api/student-profile.queries";
import type { StudentProfile } from "@/features/student-profile/types/student-profile.types";

export async function getFamilyProfile(
  user: Pick<AuthenticatedUser, "role">,
): Promise<StudentProfile> {
  const profile =
    user.role === GUARDIAN_ROLE ? await getSelectedStudentProfile() : await getOwnStudentProfile();

  if (!profile) {
    notFound();
  }

  return profile;
}

async function getSelectedStudentProfile(): Promise<StudentProfile | null> {
  const student = await getSelectedStudent();

  if (!student) {
    redirect(STUDENT_CHOICE_PATH);
  }

  return getStudentProfile(student.id);
}
