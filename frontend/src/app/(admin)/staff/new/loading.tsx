import { StaffFormSkeleton } from "@/features/staff/components/staff-form-skeleton";
import { NEW_STAFF_MEMBER_TITLE } from "@/features/staff/constants/staff-messages";
import { PageContainer } from "@/shared/components/layout/page-container";

export default function NewStaffMemberLoading() {
  return (
    <PageContainer>
      <StaffFormSkeleton title={NEW_STAFF_MEMBER_TITLE} withPassword />
    </PageContainer>
  );
}
