import { createLoader, parseAsStringLiteral } from "nuqs/server";

import type { CourseStatusFilter } from "@/features/courses/types/course.types";
import type { FilterOption } from "@/shared/components/list/filter-pills";
import { listSearchParams } from "@/shared/lib/list/list-search-params";

export const COURSE_STATUS_FILTERS = [
  "ATIVOS",
  "INATIVOS",
  "TODOS",
] as const satisfies readonly CourseStatusFilter[];

export const DEFAULT_COURSE_STATUS_FILTER: CourseStatusFilter = "ATIVOS";

export const courseFilterParsers = {
  status: parseAsStringLiteral(COURSE_STATUS_FILTERS).withDefault(DEFAULT_COURSE_STATUS_FILTER),
};

export const courseStatusOptions: readonly FilterOption<CourseStatusFilter>[] = [
  { value: "ATIVOS", label: "Ativos" },
  { value: "INATIVOS", label: "Inativos" },
  { value: "TODOS", label: "Todos" },
];

export function courseStatusFilterLabel(status: CourseStatusFilter): string {
  return courseStatusOptions.find((option) => option.value === status)?.label ?? status;
}

export const loadCourseListParams = createLoader({
  ...listSearchParams,
  ...courseFilterParsers,
});
