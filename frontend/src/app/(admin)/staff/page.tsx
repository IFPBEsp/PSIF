import type { SearchParams } from "nuqs/server";

import { requireRouteAccess } from "@/features/auth/api/require-route-access";
import { can } from "@/features/auth/lib/permissions";
import { listStaff } from "@/features/staff/api/staff.queries";
import { CreateStaffMemberButton } from "@/features/staff/components/create-staff-member-button";
import { StaffList } from "@/features/staff/components/staff-list";
import { STAFF_TITLE } from "@/features/staff/constants/staff-messages";
import { loadStaffListParams } from "@/features/staff/lib/staff-filters";
import { STAFF_PATH } from "@/features/staff/lib/staff-routes";
import { PageContainer } from "@/shared/components/layout/page-container";
import { PageHeader } from "@/shared/components/layout/page-header";

type StaffPageProps = Readonly<{
  searchParams: Promise<SearchParams>;
}>;

export default async function StaffPage({ searchParams }: StaffPageProps) {
  const access = await requireRouteAccess(STAFF_PATH);

  if (!access.allowed) {
    return null;
  }

  const { page, search, status } = await loadStaffListParams(searchParams);
  const staff = await listStaff({ page, search, status });
  const permissions = {
    canCreate: can(access.user, "STAFF_CREATE"),
    canUpdate: can(access.user, "STAFF_UPDATE"),
    canChangeStatus: can(access.user, "STAFF_CHANGE_STATUS"),
    canResetPassword: can(access.user, "USERS_RESET_PASSWORD"),
  };

  return (
    <PageContainer>
      <PageHeader
        title={STAFF_TITLE}
        actions={permissions.canCreate ? <CreateStaffMemberButton /> : undefined}
      />
      <StaffList page={staff} permissions={permissions} currentUserId={access.user.id} />
    </PageContainer>
  );
}
