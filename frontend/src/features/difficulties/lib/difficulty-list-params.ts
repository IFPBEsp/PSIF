import type { DifficultyListQuery } from "@/features/difficulties/types/difficulty.types";
import type { ListDifficultiesParams } from "@/generated/api/schemas";
import { LIST_PAGE_SIZE } from "@/shared/lib/list/list-search-params";

export function toListDifficultiesParams({
  search,
  type,
  status,
  page,
}: DifficultyListQuery): ListDifficultiesParams {
  const params: ListDifficultiesParams = { status, page, size: LIST_PAGE_SIZE };
  const term = search?.trim();

  if (term) {
    params.q = term;
  }

  if (type !== "TODOS") {
    params.type = type;
  }

  return params;
}
