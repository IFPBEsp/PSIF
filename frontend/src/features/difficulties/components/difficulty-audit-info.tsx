import { buildDifficultyAuditSummary } from "@/features/difficulties/lib/difficulty-audit";
import type { Difficulty } from "@/features/difficulties/types/difficulty.types";

type DifficultyAuditInfoProps = Readonly<{
  difficulty: Difficulty;
}>;

export function DifficultyAuditInfo({ difficulty }: DifficultyAuditInfoProps) {
  const { created, updated } = buildDifficultyAuditSummary(difficulty);

  return (
    <div className="text-small text-ink-700 flex flex-col gap-0.5">
      <p>{created}</p>
      {updated ? <p>{updated}</p> : null}
    </div>
  );
}
