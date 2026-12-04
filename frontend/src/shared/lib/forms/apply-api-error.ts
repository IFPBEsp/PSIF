import type { FieldPath, FieldValues, UseFormSetError } from "react-hook-form";

import type { ApiError } from "@/shared/lib/api/api-error";

type ApplyApiErrorOptions<TFieldValues extends FieldValues> = {
  fields: readonly FieldPath<TFieldValues>[];
  fieldMap?: Partial<Record<string, FieldPath<TFieldValues>>>;
};

export function applyApiError<TFieldValues extends FieldValues>(
  error: ApiError,
  setError: UseFormSetError<TFieldValues>,
  { fields, fieldMap = {} }: ApplyApiErrorOptions<TFieldValues>,
): string | null {
  const unmatched: string[] = [];
  let firstField = true;

  for (const [backendField, message] of Object.entries(error.fields ?? {})) {
    const field = fieldMap[backendField] ?? findField(fields, backendField);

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
  fields: readonly FieldPath<TFieldValues>[],
  name: string,
): FieldPath<TFieldValues> | undefined {
  return fields.find((field) => field === name);
}
