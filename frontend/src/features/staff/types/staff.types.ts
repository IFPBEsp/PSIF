import {
  StaffMemberResponseStatus,
  type AuditActorResponse,
  type ListStaffStatus,
  type StaffMemberResponse,
} from "@/generated/api/schemas";

/**
 * Pessoa da equipe como o backend devolve. O OpenAPI marca `createdBy` e `updatedBy` como
 * anuláveis, mas o Orval perde o nulo quando o campo é uma referência; aqui o nulo volta ao tipo.
 * A primeira conta, criada na implantação, não tem autor (RG-27).
 */
export type StaffMember = Omit<StaffMemberResponse, "createdBy" | "updatedBy"> & {
  createdBy: AuditActorResponse | null;
  updatedBy: AuditActorResponse | null;
};

export type CreatedStaffMember = Readonly<{
  member: StaffMember;
  provisionalPassword: string;
}>;

export type StaffStatusFilter = ListStaffStatus;

export type StaffListQuery = {
  search: string | null;
  status: StaffStatusFilter;
  page: number;
};

export function isStaffMemberInactive(member: Pick<StaffMember, "status">): boolean {
  return member.status === StaffMemberResponseStatus.INACTIVE;
}
