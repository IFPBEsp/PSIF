export const MIN_SEARCH_LENGTH = 2;

export function normalizeSearchTerm(raw: string | null | undefined): string | null {
  const term = raw?.trim() ?? "";

  return term.length >= MIN_SEARCH_LENGTH ? term : null;
}
