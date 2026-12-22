"use client";

import Link from "next/link";

import {
  EDIT_STAFF_MEMBER_LABEL,
  INACTIVATE_STAFF_MEMBER_LABEL,
  REACTIVATE_STAFF_MEMBER_LABEL,
  RESET_PASSWORD_LABEL,
} from "@/features/staff/constants/staff-messages";
import { isStaffMemberInactive, type StaffMember } from "@/features/staff/types/staff.types";
import { Button } from "@/shared/components/ui/button";
import { cn } from "@/shared/lib/cn";

export type StaffAction = "resetPassword" | "inactivate" | "reactivate";

type StaffRowActionsProps = Readonly<{
  member: StaffMember;
  /** A própria pessoa logada: sem "Redefinir senha" e sem "Inativar" (RN-07, RN-08). */
  isSelf: boolean;
  editHref: string | null;
  onResetPassword: ((member: StaffMember) => void) | null;
  onChangeStatus: ((member: StaffMember, action: StaffAction) => void) | null;
  className?: string;
}>;

export function StaffRowActions({
  member,
  isSelf,
  editHref,
  onResetPassword,
  onChangeStatus,
  className,
}: StaffRowActionsProps) {
  const inactive = isStaffMemberInactive(member);
  const canResetPassword = onResetPassword !== null && !isSelf && !inactive;
  const canChangeStatus = onChangeStatus !== null && (inactive || !isSelf);

  if (!editHref && !canResetPassword && !canChangeStatus) {
    return null;
  }

  const target = <span className="sr-only"> {member.name}</span>;

  return (
    <div className={cn("flex flex-wrap items-center gap-1 md:justify-end", className)}>
      {editHref ? (
        <Button asChild variant="ghost" size="sm">
          <Link href={editHref}>
            {EDIT_STAFF_MEMBER_LABEL}
            {target}
          </Link>
        </Button>
      ) : null}
      {canResetPassword ? (
        <Button type="button" variant="ghost" size="sm" onClick={() => onResetPassword(member)}>
          {RESET_PASSWORD_LABEL}
          <span className="sr-only"> de {member.name}</span>
        </Button>
      ) : null}
      {canChangeStatus ? (
        <Button
          type="button"
          variant={inactive ? "ghost" : "danger"}
          size="sm"
          onClick={() => onChangeStatus(member, inactive ? "reactivate" : "inactivate")}
        >
          {inactive ? REACTIVATE_STAFF_MEMBER_LABEL : INACTIVATE_STAFF_MEMBER_LABEL}
          {target}
        </Button>
      ) : null}
    </div>
  );
}
