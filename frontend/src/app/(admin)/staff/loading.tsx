import { staffSkeletonColumns } from "@/features/staff/components/staff-columns";
import { STAFF_TITLE } from "@/features/staff/constants/staff-messages";
import { PageContainer } from "@/shared/components/layout/page-container";
import { PageHeader } from "@/shared/components/layout/page-header";
import { TableSkeleton } from "@/shared/components/list/table-skeleton";

export default function StaffLoading() {
  return (
    <PageContainer>
      <PageHeader title={STAFF_TITLE} />
      <TableSkeleton columns={staffSkeletonColumns} cards />
    </PageContainer>
  );
}
