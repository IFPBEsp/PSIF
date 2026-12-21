import type { SearchParams } from "nuqs/server";

import { requireRouteAccess } from "@/features/auth/api/require-route-access";
import { CourseForm } from "@/features/courses/components/course-form";
import { COURSES_PATH, NEW_COURSE_PATH } from "@/features/courses/lib/course-routes";
import { PageContainer } from "@/shared/components/layout/page-container";
import { RETURN_TO_PARAM, resolveListReturn } from "@/shared/lib/list/list-return";

type NewCoursePageProps = Readonly<{
  searchParams: Promise<SearchParams>;
}>;

export default async function NewCoursePage({ searchParams }: NewCoursePageProps) {
  const access = await requireRouteAccess(NEW_COURSE_PATH);

  if (!access.allowed) {
    return null;
  }

  const returnHref = resolveListReturn((await searchParams)[RETURN_TO_PARAM], COURSES_PATH);

  return (
    <PageContainer>
      <CourseForm course={null} returnHref={returnHref} />
    </PageContainer>
  );
}
