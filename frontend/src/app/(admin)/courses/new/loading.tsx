import { CourseFormSkeleton } from "@/features/courses/components/course-form-skeleton";
import { NEW_COURSE_TITLE } from "@/features/courses/constants/course-messages";
import { PageContainer } from "@/shared/components/layout/page-container";

export default function NewCourseLoading() {
  return (
    <PageContainer>
      <CourseFormSkeleton title={NEW_COURSE_TITLE} />
    </PageContainer>
  );
}
