"use client";

import { useRouter } from "next/navigation";

import {
  inactivateStaffMemberAction,
  reactivateStaffMemberAction,
  resetStaffPasswordAction,
} from "@/features/staff/api/staff.actions";
import type { StaffAction } from "@/features/staff/components/staff-row-actions";
import {
  INACTIVATE_STAFF_MEMBER_CONSEQUENCE,
  INACTIVATE_STAFF_MEMBER_LABEL,
  PASSWORD_RESET_MESSAGE,
  REACTIVATE_STAFF_MEMBER_CONSEQUENCE,
  REACTIVATE_STAFF_MEMBER_LABEL,
  RESET_PASSWORD_CONSEQUENCE,
  RESET_PASSWORD_LABEL,
  STAFF_MEMBER_INACTIVATED_MESSAGE,
  STAFF_MEMBER_REACTIVATED_MESSAGE,
  inactivateStaffMemberTitle,
  reactivateStaffMemberTitle,
  resetPasswordTitle,
} from "@/features/staff/constants/staff-messages";
import type { StaffMember } from "@/features/staff/types/staff.types";
import { ConfirmDialog } from "@/shared/components/confirm-dialog";
import { notify } from "@/shared/lib/notify";

export type StaffActionTarget = Readonly<{
  member: StaffMember;
  action: StaffAction;
}>;

const confirmations = {
  resetPassword: {
    title: resetPasswordTitle,
    consequence: RESET_PASSWORD_CONSEQUENCE,
    confirmLabel: RESET_PASSWORD_LABEL,
    pendingLabel: "Redefinindo…",
    tone: "danger",
  },
  inactivate: {
    title: inactivateStaffMemberTitle,
    consequence: INACTIVATE_STAFF_MEMBER_CONSEQUENCE,
    confirmLabel: INACTIVATE_STAFF_MEMBER_LABEL,
    pendingLabel: "Inativando…",
    tone: "danger",
  },
  reactivate: {
    title: reactivateStaffMemberTitle,
    consequence: REACTIVATE_STAFF_MEMBER_CONSEQUENCE,
    confirmLabel: REACTIVATE_STAFF_MEMBER_LABEL,
    pendingLabel: "Reativando…",
    tone: "default",
  },
} as const;

type StaffActionConfirmProps = Readonly<{
  target: StaffActionTarget | null;
  open: boolean;
  onOpenChange: (open: boolean) => void;
  /** Recebe a pessoa e a senha provisória depois de uma redefinição confirmada. */
  onPasswordReset: (member: StaffMember, password: string) => void;
}>;

export function StaffActionConfirm({
  target,
  open,
  onOpenChange,
  onPasswordReset,
}: StaffActionConfirmProps) {
  const router = useRouter();

  if (!target) {
    return null;
  }

  const { member, action } = target;
  const confirmation = confirmations[action];

  async function confirm() {
    if (action === "resetPassword") {
      const result = await resetStaffPasswordAction(member.id);

      if (result.ok) {
        notify.success(PASSWORD_RESET_MESSAGE);
        onPasswordReset(member, result.data.provisionalPassword);
        router.refresh();
      }

      return result;
    }

    const result =
      action === "inactivate"
        ? await inactivateStaffMemberAction(member.id)
        : await reactivateStaffMemberAction(member.id);

    if (result.ok) {
      notify.success(
        action === "inactivate"
          ? STAFF_MEMBER_INACTIVATED_MESSAGE
          : STAFF_MEMBER_REACTIVATED_MESSAGE,
      );
      router.refresh();
    }

    return result;
  }

  return (
    <ConfirmDialog
      open={open}
      onOpenChange={onOpenChange}
      title={confirmation.title(member.name)}
      consequence={confirmation.consequence}
      confirmLabel={confirmation.confirmLabel}
      pendingLabel={confirmation.pendingLabel}
      tone={confirmation.tone}
      onConfirm={confirm}
    />
  );
}
