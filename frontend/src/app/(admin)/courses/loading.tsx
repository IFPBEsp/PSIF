import { courseSkeletonColumns } from "@/features/courses/components/courses-columns";
import { COURSES_TITLE } from "@/features/courses/constants/course-messages";
import { PageContainer } from "@/shared/components/layout/page-container";
import { PageHeader } from "@/shared/components/layout/page-header";
import { TableSkeleton } from "@/shared/components/list/table-skeleton";

export default function CoursesLoading() {
  return (
    <PageContainer>
      <PageHeader title={COURSES_TITLE} />
      <TableSkeleton columns={courseSkeletonColumns} cards />
    </PageContainer>
  );
}
