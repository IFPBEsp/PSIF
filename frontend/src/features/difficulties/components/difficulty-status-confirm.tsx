"use client";

import { useRouter } from "next/navigation";

import { inactivateDifficultyAction } from "@/features/difficulties/api/inactivate-difficulty.action";
import { reactivateDifficultyAction } from "@/features/difficulties/api/reactivate-difficulty.action";
import type { DifficultyStatusChange } from "@/features/difficulties/components/difficulty-row-actions";
import {
  DIFFICULTY_INACTIVATE_CONFIRM_LABEL,
  DIFFICULTY_INACTIVATE_PENDING_LABEL,
  DIFFICULTY_INACTIVATE_TITLE,
  DIFFICULTY_INACTIVATED_MESSAGE,
  DIFFICULTY_REACTIVATE_CONFIRM_LABEL,
  DIFFICULTY_REACTIVATE_PENDING_LABEL,
  DIFFICULTY_REACTIVATE_TITLE,
  DIFFICULTY_REACTIVATED_MESSAGE,
  inactivateDifficultyConsequence,
  reactivateDifficultyConsequence,
} from "@/features/difficulties/constants/difficulty-messages";
import type { Difficulty } from "@/features/difficulties/types/difficulty.types";
import { ConfirmDialog } from "@/shared/components/confirm-dialog";
import { notify } from "@/shared/lib/notify";

export type DifficultyStatusTarget = Readonly<{
  difficulty: Difficulty;
  change: DifficultyStatusChange;
}>;

type DifficultyStatusConfirmProps = Readonly<{
  target: DifficultyStatusTarget | null;
  open: boolean;
  onOpenChange: (open: boolean) => void;
}>;

export function DifficultyStatusConfirm({
  target,
  open,
  onOpenChange,
}: DifficultyStatusConfirmProps) {
  const router = useRouter();

  if (!target) {
    return null;
  }

  const isInactivate = target.change === "inactivate";

  async function handleConfirm() {
    if (!target) {
      return;
    }

    const result = isInactivate
      ? await inactivateDifficultyAction(target.difficulty.id)
      : await reactivateDifficultyAction(target.difficulty.id);

    if (result.ok) {
      notify.success(
        isInactivate ? DIFFICULTY_INACTIVATED_MESSAGE : DIFFICULTY_REACTIVATED_MESSAGE,
      );
      router.refresh();
    }

    return result;
  }

  return (
    <ConfirmDialog
      open={open}
      onOpenChange={onOpenChange}
      title={isInactivate ? DIFFICULTY_INACTIVATE_TITLE : DIFFICULTY_REACTIVATE_TITLE}
      consequence={
        isInactivate
          ? inactivateDifficultyConsequence(target.difficulty.name)
          : reactivateDifficultyConsequence(target.difficulty.name)
      }
      tone={isInactivate ? "danger" : "default"}
      confirmLabel={
        isInactivate ? DIFFICULTY_INACTIVATE_CONFIRM_LABEL : DIFFICULTY_REACTIVATE_CONFIRM_LABEL
      }
      pendingLabel={
        isInactivate ? DIFFICULTY_INACTIVATE_PENDING_LABEL : DIFFICULTY_REACTIVATE_PENDING_LABEL
      }
      onConfirm={handleConfirm}
    />
  );
}
