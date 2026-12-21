import { z } from "zod";

export const STAFF_PATH = "/staff";
export const NEW_STAFF_MEMBER_PATH = `${STAFF_PATH}/new`;

export function editStaffMemberPath(id: string): string {
  return `${STAFF_PATH}/${id}/edit`;
}

const staffMemberIdSchema = z.guid();

/** Confere o id antes de montar a URL do backend, para não aceitar caminhos como "../users". */
export function isStaffMemberId(value: unknown): value is string {
  return staffMemberIdSchema.safeParse(value).success;
}
