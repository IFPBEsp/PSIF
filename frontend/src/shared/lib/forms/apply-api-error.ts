import type { FieldPath, FieldValues, UseFormSetError } from "react-hook-form";

import type { ApiError } from "@/shared/lib/api/api-error";

type ApplyApiErrorOptions<TFieldValues extends FieldValues> = {
  values: TFieldValues;
  fieldMap?: Partial<Record<string, FieldPath<TFieldValues>>>;
};

const INDEX_PATTERN = /\[(\d+)\]/g;

export function applyApiError<TFieldValues extends FieldValues>(
  error: ApiError,
  setError: UseFormSetError<TFieldValues>,
  { values, fieldMap = {} }: ApplyApiErrorOptions<TFieldValues>,
): string | null {
  const unmatched: string[] = [];
  let firstField = true;

  for (const [backendField, message] of Object.entries(error.fields ?? {})) {
    const mapped = Object.hasOwn(fieldMap, backendField) ? fieldMap[backendField] : undefined;
    const field = mapped ?? findField(values, backendField);

    if (!field) {
      unmatched.push(message);
      continue;
    }

    setError(field, { type: "server", message }, { shouldFocus: firstField });
    firstField = false;
  }

  if (!firstField && unmatched.length === 0) {
    return null;
  }

  return unmatched.length > 0 ? unmatched.join(" ") : error.detail;
}

function findField<TFieldValues extends FieldValues>(
  values: TFieldValues,
  backendField: string,
): FieldPath<TFieldValues> | undefined {
  const path = backendField.replace(INDEX_PATTERN, ".$1");
  let current: unknown = values;

  for (const key of path.split(".")) {
    if (typeof current !== "object" || current === null || !Object.hasOwn(current, key)) {
      return undefined;
    }

    current = (current as Record<string, unknown>)[key];
  }

  return path as FieldPath<TFieldValues>;
}
