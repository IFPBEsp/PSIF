import { CourseFormSkeleton } from "@/features/courses/components/course-form-skeleton";
import { EDIT_COURSE_TITLE } from "@/features/courses/constants/course-messages";
import { PageContainer } from "@/shared/components/layout/page-container";

export default function EditCourseLoading() {
  return (
    <PageContainer>
      <CourseFormSkeleton title={EDIT_COURSE_TITLE} />
    </PageContainer>
  );
}
