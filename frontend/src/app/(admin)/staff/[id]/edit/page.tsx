import { notFound } from "next/navigation";
import type { SearchParams } from "nuqs/server";

import { requireRouteAccess } from "@/features/auth/api/require-route-access";
import { findStaffMember, listStaffJobTitles } from "@/features/staff/api/staff.queries";
import { StaffForm } from "@/features/staff/components/staff-form";
import { STAFF_PATH, editStaffMemberPath } from "@/features/staff/lib/staff-routes";
import { PageContainer } from "@/shared/components/layout/page-container";
import { RETURN_TO_PARAM, resolveListReturn } from "@/shared/lib/list/list-return";

type EditStaffMemberPageProps = Readonly<{
  params: Promise<{ id: string }>;
  searchParams: Promise<SearchParams>;
}>;

export default async function EditStaffMemberPage({
  params,
  searchParams,
}: EditStaffMemberPageProps) {
  const { id } = await params;
  const access = await requireRouteAccess(editStaffMemberPath(id));

  if (!access.allowed) {
    return null;
  }

  const [member, jobTitles] = await Promise.all([findStaffMember(id), listStaffJobTitles()]);

  if (!member) {
    notFound();
  }

  const returnHref = resolveListReturn((await searchParams)[RETURN_TO_PARAM], STAFF_PATH);

  return (
    <PageContainer>
      <StaffForm
        key={member.updatedAt ?? member.createdAt}
        member={member}
        jobTitleSuggestions={jobTitles}
        returnHref={returnHref}
      />
    </PageContainer>
  );
}
