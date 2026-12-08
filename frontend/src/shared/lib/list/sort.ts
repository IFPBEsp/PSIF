export type SortDirection = "asc" | "desc";

export type SortState = {
  key: string;
  direction: SortDirection;
};

export function parseSort(value: string | null | undefined): SortState | null {
  if (!value) {
    return null;
  }

  const [key, direction] = value.split(",");

  if (!key || (direction !== "asc" && direction !== "desc")) {
    return null;
  }

  return { key, direction };
}

export function serializeSort(sort: SortState): string {
  return `${sort.key},${sort.direction}`;
}

export function nextSort(current: SortState | null, key: string): SortState {
  if (current?.key === key && current.direction === "asc") {
    return { key, direction: "desc" };
  }

  return { key, direction: "asc" };
}

export function toAriaSort(
  current: SortState | null,
  key: string,
): "ascending" | "descending" | "none" {
  if (current?.key !== key) {
    return "none";
  }

  return current.direction === "asc" ? "ascending" : "descending";
}
