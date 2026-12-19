import type { CourseListQuery } from "@/features/courses/types/course.types";
import type { ListCoursesParams } from "@/generated/api/schemas";
import { LIST_PAGE_SIZE } from "@/shared/lib/list/list-search-params";

export function toListCoursesParams({ search, status, page }: CourseListQuery): ListCoursesParams {
  const params: ListCoursesParams = { status, page, size: LIST_PAGE_SIZE };
  const term = search?.trim();

  if (term) {
    params.q = term;
  }

  return params;
}
