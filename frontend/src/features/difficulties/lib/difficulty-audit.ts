import type { Difficulty } from "@/features/difficulties/types/difficulty.types";
import { formatDate } from "@/shared/utils/date";

export type DifficultyAuditSummary = Readonly<{
  created: string;
  updated: string | null;
}>;

export function buildDifficultyAuditSummary(
  difficulty: Pick<Difficulty, "createdAt" | "createdBy" | "updatedAt" | "updatedBy">,
): DifficultyAuditSummary {
  const createdDate = formatDate(difficulty.createdAt);
  const created = difficulty.createdBy
    ? `Criado em ${createdDate} por ${difficulty.createdBy.name}.`
    : `Criado em ${createdDate}.`;

  if (!difficulty.updatedAt) {
    return { created, updated: null };
  }

  const updatedDate = formatDate(difficulty.updatedAt);
  const updated = difficulty.updatedBy
    ? `Editado em ${updatedDate} por ${difficulty.updatedBy.name}.`
    : `Editado em ${updatedDate}.`;

  return { created, updated };
}
