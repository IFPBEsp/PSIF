import type { SearchParams } from "nuqs/server";

import { requireRouteAccess } from "@/features/auth/api/require-route-access";
import { listStaffJobTitles } from "@/features/staff/api/staff.queries";
import { StaffForm } from "@/features/staff/components/staff-form";
import { NEW_STAFF_MEMBER_PATH, STAFF_PATH } from "@/features/staff/lib/staff-routes";
import { PageContainer } from "@/shared/components/layout/page-container";
import { RETURN_TO_PARAM, resolveListReturn } from "@/shared/lib/list/list-return";

type NewStaffMemberPageProps = Readonly<{
  searchParams: Promise<SearchParams>;
}>;

export default async function NewStaffMemberPage({ searchParams }: NewStaffMemberPageProps) {
  const access = await requireRouteAccess(NEW_STAFF_MEMBER_PATH);

  if (!access.allowed) {
    return null;
  }

  const jobTitles = await listStaffJobTitles();
  const returnHref = resolveListReturn((await searchParams)[RETURN_TO_PARAM], STAFF_PATH);

  return (
    <PageContainer>
      <StaffForm member={null} jobTitleSuggestions={jobTitles} returnHref={returnHref} />
    </PageContainer>
  );
}
