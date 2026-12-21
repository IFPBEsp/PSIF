import type { StaffMember } from "@/features/staff/types/staff.types";
import { formatDate } from "@/shared/utils/date";

type AuditEntry = Readonly<{ label: string; at: string; by: { name: string } | null }>;

function describe({ label, at, by }: AuditEntry): string {
  const date = `${label} ${formatDate(at)}`;

  return by ? `${date} por ${by.name}` : date;
}

/** A primeira conta, criada na implantação, não tem autor: aparece só "Criado em dd/mm/aaaa". */
export function describeStaffMemberAudit(
  member: Pick<StaffMember, "createdAt" | "createdBy" | "updatedAt" | "updatedBy">,
): string[] {
  const lines = [describe({ label: "Criado em", at: member.createdAt, by: member.createdBy })];

  if (member.updatedAt) {
    lines.push(describe({ label: "Editado em", at: member.updatedAt, by: member.updatedBy }));
  }

  return lines;
}
