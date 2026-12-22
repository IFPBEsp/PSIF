import { notFound } from "next/navigation";
import type { SearchParams } from "nuqs/server";

import { requireRouteAccess } from "@/features/auth/api/require-route-access";
import { findCourse } from "@/features/courses/api/courses.queries";
import { CourseForm } from "@/features/courses/components/course-form";
import { COURSES_PATH, editCoursePath } from "@/features/courses/lib/course-routes";
import { PageContainer } from "@/shared/components/layout/page-container";
import { RETURN_TO_PARAM, resolveListReturn } from "@/shared/lib/list/list-return";

type EditCoursePageProps = Readonly<{
  params: Promise<{ id: string }>;
  searchParams: Promise<SearchParams>;
}>;

export default async function EditCoursePage({ params, searchParams }: EditCoursePageProps) {
  const { id } = await params;
  const access = await requireRouteAccess(editCoursePath(id));

  if (!access.allowed) {
    return null;
  }

  const course = await findCourse(id);

  if (!course) {
    notFound();
  }

  const returnHref = resolveListReturn((await searchParams)[RETURN_TO_PARAM], COURSES_PATH);

  return (
    <PageContainer>
      <CourseForm
        key={course.updatedAt ?? course.createdAt}
        course={course}
        returnHref={returnHref}
      />
    </PageContainer>
  );
}
