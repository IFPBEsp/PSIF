import Link from "next/link";
import type { ReactNode } from "react";

import {
  STAFF_FIELD_LABELS,
  STAFF_STATUS_FILTER_LABEL,
  STAFF_STATUS_LABELS,
} from "@/features/staff/constants/staff-messages";
import type { StaffMember } from "@/features/staff/types/staff.types";
import type { DataTableColumn } from "@/shared/components/list/data-table";
import { StatusBadge, type StatusTone } from "@/shared/components/status-badge";

export const ACTIONS_COLUMN_HEADER = "Ações";

const EMAIL_COLUMN_HEADER = "E-mail";

export const staffSkeletonColumns = [
  { id: "name", header: STAFF_FIELD_LABELS.name },
  { id: "jobTitle", header: STAFF_FIELD_LABELS.jobTitle },
  { id: "email", header: EMAIL_COLUMN_HEADER },
  { id: "status", header: STAFF_STATUS_FILTER_LABEL },
] as const;

const STATUS_TONES: Record<StaffMember["status"], StatusTone> = {
  ACTIVE: "success",
  AWAITING_FIRST_ACCESS: "info",
  INACTIVE: "neutral",
};

export function StaffStatusBadge({ member }: Readonly<{ member: StaffMember }>) {
  return (
    <StatusBadge tone={STATUS_TONES[member.status]} label={STAFF_STATUS_LABELS[member.status]} />
  );
}

export type StaffEditHref = ((member: StaffMember) => string) | null;

/** Nome como link para a edição (célula-chave do §11.8); sem permissão de editar, só o texto. */
function StaffName({
  member,
  editHref,
}: Readonly<{ member: StaffMember; editHref: StaffEditHref }>) {
  if (!editHref) {
    return <span className="text-primary font-semibold">{member.name}</span>;
  }

  return (
    <Link
      href={editHref(member)}
      className="text-primary focus-visible:ring-ring rounded-sm font-semibold underline-offset-4 hover:underline focus-visible:ring-2 focus-visible:outline-none"
    >
      {member.name}
    </Link>
  );
}

export function buildStaffColumns(
  renderActions: ((member: StaffMember) => ReactNode) | null,
  editHref: StaffEditHref,
): DataTableColumn<StaffMember>[] {
  const columns: DataTableColumn<StaffMember>[] = [
    {
      id: "name",
      header: STAFF_FIELD_LABELS.name,
      cell: (member) => <StaffName member={member} editHref={editHref} />,
    },
    { id: "jobTitle", header: STAFF_FIELD_LABELS.jobTitle, cell: (member) => member.jobTitle },
    {
      id: "email",
      header: EMAIL_COLUMN_HEADER,
      cell: (member) => <span className="break-all">{member.email}</span>,
    },
    {
      id: "status",
      header: STAFF_STATUS_FILTER_LABEL,
      cell: (member) => <StaffStatusBadge member={member} />,
    },
  ];

  if (renderActions) {
    columns.push({
      id: "actions",
      header: ACTIONS_COLUMN_HEADER,
      hideHeader: true,
      className: "text-right",
      cell: renderActions,
    });
  }

  return columns;
}

type StaffCardProps = Readonly<{
  member: StaffMember;
  editHref: StaffEditHref;
  actions: ReactNode;
}>;

export function StaffCard({ member, editHref, actions }: StaffCardProps) {
  return (
    <article className="flex flex-col gap-3 p-4">
      <div className="flex items-start justify-between gap-3">
        <div className="flex min-w-0 flex-col gap-1">
          <h3 className="text-body">
            <StaffName member={member} editHref={editHref} />
          </h3>
          <p className="text-body">{member.jobTitle}</p>
          <p className="text-small text-ink-700 break-all">{member.email}</p>
        </div>
        <StaffStatusBadge member={member} />
      </div>
      {actions}
    </article>
  );
}
