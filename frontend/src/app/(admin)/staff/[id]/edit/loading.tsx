import { StaffFormSkeleton } from "@/features/staff/components/staff-form-skeleton";
import { EDIT_STAFF_MEMBER_TITLE } from "@/features/staff/constants/staff-messages";
import { PageContainer } from "@/shared/components/layout/page-container";

export default function EditStaffMemberLoading() {
  return (
    <PageContainer>
      <StaffFormSkeleton title={EDIT_STAFF_MEMBER_TITLE} withPassword={false} />
    </PageContainer>
  );
}
