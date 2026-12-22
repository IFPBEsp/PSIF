import { createLoader, parseAsStringLiteral } from "nuqs/server";

import { DIFFICULTY_TYPE_LABELS } from "@/features/difficulties/constants/difficulty-messages";
import {
  difficultyTypes,
  type DifficultyStatusFilter,
  type DifficultyTypeFilter,
} from "@/features/difficulties/types/difficulty.types";
import type { FilterOption } from "@/shared/components/list/filter-pills";
import { listSearchParams } from "@/shared/lib/list/list-search-params";

const difficultyStatusValues = [
  "ATIVOS",
  "INATIVOS",
  "TODOS",
] as const satisfies readonly DifficultyStatusFilter[];

const difficultyTypeFilterValues = [
  "TODOS",
  ...difficultyTypes,
] as const satisfies readonly DifficultyTypeFilter[];

export const DEFAULT_DIFFICULTY_STATUS_FILTER: DifficultyStatusFilter = "ATIVOS";
export const DEFAULT_DIFFICULTY_TYPE_FILTER: DifficultyTypeFilter = "TODOS";

export const difficultyStatusOptions: readonly FilterOption<DifficultyStatusFilter>[] = [
  { value: "ATIVOS", label: "Ativas" },
  { value: "INATIVOS", label: "Inativas" },
  { value: "TODOS", label: "Todas" },
];

export const difficultyTypeFilterOptions: readonly FilterOption<DifficultyTypeFilter>[] = [
  { value: "TODOS", label: "Todos" },
  ...difficultyTypes.map((type) => ({ value: type, label: DIFFICULTY_TYPE_LABELS[type] })),
];

export const difficultyFilterParsers = {
  type: parseAsStringLiteral(difficultyTypeFilterValues).withDefault(
    DEFAULT_DIFFICULTY_TYPE_FILTER,
  ),
  status: parseAsStringLiteral(difficultyStatusValues).withDefault(
    DEFAULT_DIFFICULTY_STATUS_FILTER,
  ),
};

export const loadDifficultyListParams = createLoader({
  ...listSearchParams,
  ...difficultyFilterParsers,
});

export function difficultyStatusFilterLabel(status: DifficultyStatusFilter): string {
  return difficultyStatusOptions.find((option) => option.value === status)?.label ?? "Ativas";
}

export function difficultyTypeFilterLabel(type: DifficultyTypeFilter): string {
  return difficultyTypeFilterOptions.find((option) => option.value === type)?.label ?? "Todos";
}
