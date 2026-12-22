import type { ReactNode } from "react";

import {
  DIFFICULTY_COLUMN_HEADERS,
  DIFFICULTY_STATUS_LABELS,
  difficultyTypeLabel,
} from "@/features/difficulties/constants/difficulty-messages";
import {
  isDifficultyActive,
  type Difficulty,
} from "@/features/difficulties/types/difficulty.types";
import type { DataTableColumn } from "@/shared/components/list/data-table";
import { StatusBadge } from "@/shared/components/status-badge";

export function buildDifficultyColumns(
  renderActions: ((difficulty: Difficulty) => ReactNode) | null,
): DataTableColumn<Difficulty>[] {
  const columns: DataTableColumn<Difficulty>[] = [
    {
      id: "name",
      header: DIFFICULTY_COLUMN_HEADERS.name,
      cell: (difficulty) => <span className="text-primary font-semibold">{difficulty.name}</span>,
    },
    {
      id: "type",
      header: DIFFICULTY_COLUMN_HEADERS.type,
      cell: (difficulty) => difficultyTypeLabel(difficulty.type),
    },
    {
      id: "activeStudentCount",
      header: DIFFICULTY_COLUMN_HEADERS.activeStudentCount,
      className: "text-right tabular-nums",
      cell: (difficulty) => difficulty.activeStudentCount,
    },
    {
      id: "status",
      header: DIFFICULTY_COLUMN_HEADERS.status,
      cell: (difficulty) => <DifficultyStatusBadge difficulty={difficulty} />,
    },
  ];

  if (renderActions) {
    columns.push({
      id: "actions",
      header: DIFFICULTY_COLUMN_HEADERS.actions,
      hideHeader: true,
      className: "text-right",
      cell: renderActions,
    });
  }

  return columns;
}

type DifficultyCardProps = Readonly<{
  difficulty: Difficulty;
  actions: ReactNode;
}>;

export function DifficultyCard({ difficulty, actions }: DifficultyCardProps) {
  return (
    <article className="flex flex-col gap-3 px-4 py-3">
      <div className="flex items-start justify-between gap-3">
        <div className="flex min-w-0 flex-col gap-0.5">
          <p className="text-body text-primary font-semibold">{difficulty.name}</p>
          <p className="text-small text-ink-700">{difficultyTypeLabel(difficulty.type)}</p>
        </div>
        <DifficultyStatusBadge difficulty={difficulty} />
      </div>
      <div className="flex flex-wrap items-center justify-between gap-2">
        <p className="text-small text-ink-700 tabular-nums">
          {difficulty.activeStudentCount === 1
            ? "1 aluno vinculado"
            : `${difficulty.activeStudentCount} alunos vinculados`}
        </p>
        {actions}
      </div>
    </article>
  );
}

function DifficultyStatusBadge({ difficulty }: { difficulty: Difficulty }) {
  const active = isDifficultyActive(difficulty);

  return (
    <StatusBadge
      tone={active ? "success" : "neutral"}
      label={DIFFICULTY_STATUS_LABELS[difficulty.status]}
    />
  );
}
