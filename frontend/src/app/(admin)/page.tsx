import { getGuardianStudentsContext } from "@/features/guardian-students/api/guardian-students";
import { canChangeStudent } from "@/features/guardian-students/lib/resolve-selected-student";
import { StudentPicker } from "@/features/guardian-students/components/student-picker";
import { PageContainer } from "@/shared/components/layout/page-container";

export default async function HomePage() {
  const guardianStudents = await getGuardianStudentsContext();

  if (!guardianStudents || !canChangeStudent(guardianStudents.students)) {
    return null;
  }

  return (
    <PageContainer>
      <StudentPicker
        students={guardianStudents.students}
        selectedId={guardianStudents.selected?.id ?? null}
      />
    </PageContainer>
  );
}
