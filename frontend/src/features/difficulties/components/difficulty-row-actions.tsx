"use client";

import Link from "next/link";

import {
  isDifficultyActive,
  type Difficulty,
} from "@/features/difficulties/types/difficulty.types";
import { Button } from "@/shared/components/ui/button";

export type DifficultyStatusChange = "inactivate" | "reactivate";

type DifficultyRowActionsProps = Readonly<{
  difficulty: Difficulty;
  editHref: string | null;
  onChangeStatus: ((difficulty: Difficulty, change: DifficultyStatusChange) => void) | null;
}>;

export function DifficultyRowActions({
  difficulty,
  editHref,
  onChangeStatus,
}: DifficultyRowActionsProps) {
  const active = isDifficultyActive(difficulty);

  return (
    <div className="flex flex-wrap items-center justify-end gap-1">
      {editHref ? (
        <Button asChild variant="ghost" size="sm">
          <Link href={editHref} aria-label={`Editar ${difficulty.name}`}>
            Editar
          </Link>
        </Button>
      ) : null}
      {onChangeStatus ? (
        <Button
          type="button"
          variant="ghost"
          size="sm"
          aria-label={`${active ? "Inativar" : "Reativar"} ${difficulty.name}`}
          onClick={() => onChangeStatus(difficulty, active ? "inactivate" : "reactivate")}
        >
          {active ? "Inativar" : "Reativar"}
        </Button>
      ) : null}
    </div>
  );
}
