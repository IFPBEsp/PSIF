import "server-only";

import { cookies } from "next/headers";

import { isCourseId } from "@/features/courses/lib/course-id";
import { toListCoursesParams } from "@/features/courses/lib/course-list-params";
import type { Course, CourseListQuery } from "@/features/courses/types/course.types";
import { getGetCourseUrl, getListCoursesUrl } from "@/generated/api/cursos/cursos";
import { isApiError } from "@/shared/lib/api/action-result";
import { authenticatedFetch } from "@/shared/lib/api/authenticated-fetch";
import { readSessionTokens } from "@/shared/lib/api/session-cookies";
import type { PageResponse } from "@/shared/types/page-response";

const NOT_FOUND_STATUS = 404;

export async function listCourses(query: CourseListQuery): Promise<PageResponse<Course>> {
  const { data } = await authenticatedFetch<PageResponse<Course>>(
    getListCoursesUrl(toListCoursesParams(query)),
    { accessToken: await readAccessToken(), cache: "no-store" },
  );

  return data;
}

export async function findCourse(id: string): Promise<Course | null> {
  if (!isCourseId(id)) {
    return null;
  }

  try {
    const { data } = await authenticatedFetch<Course>(getGetCourseUrl(id), {
      accessToken: await readAccessToken(),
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

async function readAccessToken(): Promise<string | undefined> {
  return readSessionTokens(await cookies()).accessToken;
}
