import {
  CourseResponseStatus,
  type AuditActorResponse,
  type CourseRequest,
  type CourseResponse,
  type ListCoursesStatus,
} from "@/generated/api/schemas";

/**
 * Curso como o backend devolve. O OpenAPI marca `createdBy` e `updatedBy` como anuláveis, mas o
 * Orval perde o nulo quando o campo é uma referência; aqui o nulo volta ao tipo.
 */
export type Course = Omit<CourseResponse, "createdBy" | "updatedBy"> & {
  createdBy: AuditActorResponse | null;
  updatedBy: AuditActorResponse | null;
};

export type CourseInput = CourseRequest;

export type CourseStatusFilter = ListCoursesStatus;

export type CourseListQuery = {
  search: string | null;
  status: CourseStatusFilter;
  page: number;
};

export function isCourseActive(course: Pick<Course, "status">): boolean {
  return course.status === CourseResponseStatus.ACTIVE;
}
