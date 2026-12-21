import "server-only";

import { cookies } from "next/headers";
import { cache } from "react";

import { isUuid } from "@/features/files/lib/file-owner";
import type { StudentProfile } from "@/features/student-profile/types/student-profile.types";
import {
  getGetMyStudentProfileUrl,
  getGetStudentProfileUrl,
} from "@/generated/api/perfil-do-aluno/perfil-do-aluno";
import { isApiError } from "@/shared/lib/api/action-result";
import { authenticatedFetch } from "@/shared/lib/api/authenticated-fetch";
import { readSessionTokens } from "@/shared/lib/api/session-cookies";

const NOT_FOUND_STATUS = 404;

export const getStudentProfile = cache(async (id: string): Promise<StudentProfile | null> => {
  return isUuid(id) ? readProfile(getGetStudentProfileUrl(id)) : null;
});

export const getOwnStudentProfile = cache(async (): Promise<StudentProfile | null> => {
  return readProfile(getGetMyStudentProfileUrl());
});

async function readProfile(path: string): Promise<StudentProfile | null> {
  const { accessToken } = readSessionTokens(await cookies());

  try {
    const { data } = await authenticatedFetch<StudentProfile>(path, {
      accessToken,
      cache: "no-store",
    });

    return data;
  } catch (error) {
    if (isApiError(error) && error.status === NOT_FOUND_STATUS) {
      return null;
    }

    throw error;
  }
}
