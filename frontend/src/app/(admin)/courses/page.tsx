import type { SearchParams } from "nuqs/server";

import { requireRouteAccess } from "@/features/auth/api/require-route-access";
import { can } from "@/features/auth/lib/permissions";
import { listCourses } from "@/features/courses/api/courses.queries";
import { CoursesList } from "@/features/courses/components/courses-list";
import { CreateCourseButton } from "@/features/courses/components/create-course-button";
import { COURSES_TITLE } from "@/features/courses/constants/course-messages";
import { loadCourseListParams } from "@/features/courses/lib/course-filters";
import { COURSES_PATH } from "@/features/courses/lib/course-routes";
import { PageContainer } from "@/shared/components/layout/page-container";
import { PageHeader } from "@/shared/components/layout/page-header";

type CoursesPageProps = Readonly<{
  searchParams: Promise<SearchParams>;
}>;

export default async function CoursesPage({ searchParams }: CoursesPageProps) {
  const access = await requireRouteAccess(COURSES_PATH);

  if (!access.allowed) {
    return null;
  }

  const { page, search, status } = await loadCourseListParams(searchParams);
  const courses = await listCourses({ page, search, status });
  const permissions = {
    canCreate: can(access.user, "COURSES_CREATE"),
    canUpdate: can(access.user, "COURSES_UPDATE"),
    canChangeStatus: can(access.user, "COURSES_CHANGE_STATUS"),
  };

  return (
    <PageContainer>
      <PageHeader
        title={COURSES_TITLE}
        actions={permissions.canCreate ? <CreateCourseButton /> : undefined}
      />
      <CoursesList page={courses} permissions={permissions} />
    </PageContainer>
  );
}
