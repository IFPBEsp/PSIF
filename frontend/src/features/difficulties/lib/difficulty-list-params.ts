import { DIFFICULTIES_PATH } from "@/features/difficulties/lib/difficulty-routes";
import type { DifficultyListQuery } from "@/features/difficulties/types/difficulty.types";
import { LIST_PAGE_SIZE } from "@/shared/lib/list/list-search-params";

const DEFAULT_SORT = "name,asc";

export function buildListDifficultiesUrl(query: DifficultyListQuery): string {
  const params = new URLSearchParams();

  if (query.search && query.search.trim().length > 0) {
    params.set("q", query.search.trim());
  }

  if (query.type !== "TODOS") {
    params.set("type", query.type);
  }

  params.set("status", query.status);
  params.set("page", String(query.page));
  params.set("size", String(LIST_PAGE_SIZE));
  params.set("sort", DEFAULT_SORT);

  return `${DIFFICULTIES_PATH}?${params.toString()}`;
}

export function buildDifficultyUrl(id: string): string {
  return `${DIFFICULTIES_PATH}/${id}`;
}

export function buildActiveDifficultiesUrl(): string {
  return `${DIFFICULTIES_PATH}/active`;
}

export function buildInactivateDifficultyUrl(id: string): string {
  return `${DIFFICULTIES_PATH}/${id}/inactivate`;
}

export function buildReactivateDifficultyUrl(id: string): string {
  return `${DIFFICULTIES_PATH}/${id}/reactivate`;
}
