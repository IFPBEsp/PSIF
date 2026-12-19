export const DIFFICULTIES_PATH = "/difficulties";
export const NEW_DIFFICULTY_PATH = "/difficulties/new";
export const DIFFICULTY_RETURN_PARAM = "returnTo";
export const DIFFICULTY_NOTICE_PARAM = "notice";

export type DifficultyNotice = "created" | "updated";

export function editDifficultyPath(id: string): string {
  return `${DIFFICULTIES_PATH}/${id}/edit`;
}

export function withDifficultyReturn(href: string, returnHref: string): string {
  const safeReturn = safeDifficultyListHref(returnHref);
  if (safeReturn === DIFFICULTIES_PATH) {
    return href;
  }

  const separator = href.includes("?") ? "&" : "?";
  return `${href}${separator}${DIFFICULTY_RETURN_PARAM}=${encodeURIComponent(safeReturn)}`;
}

export function safeDifficultyListHref(value: string | null | undefined): string {
  if (!value) {
    return DIFFICULTIES_PATH;
  }

  if (value === DIFFICULTIES_PATH) {
    return DIFFICULTIES_PATH;
  }

  if (value.startsWith(`${DIFFICULTIES_PATH}?`)) {
    return value;
  }

  return DIFFICULTIES_PATH;
}

export function withDifficultyNotice(href: string, notice: DifficultyNotice): string {
  const [pathname = DIFFICULTIES_PATH, rawQuery = ""] = href.split("?");
  const params = new URLSearchParams(rawQuery);
  params.set(DIFFICULTY_NOTICE_PARAM, notice);
  return `${pathname}?${params.toString()}`;
}
