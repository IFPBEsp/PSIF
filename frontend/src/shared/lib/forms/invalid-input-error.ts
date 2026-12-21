import type { z } from "zod";

import type { ApiError } from "@/shared/lib/api/api-error";

const BAD_REQUEST_STATUS = 400;
const INVALID_INPUT_TITLE = "Dados inválidos";
const INVALID_INPUT_DETAIL = "Revise os campos destacados e salve de novo.";

export function invalidInputError(error: z.ZodError): ApiError {
  const fields: Record<string, string> = {};

  for (const issue of error.issues) {
    const path = issue.path.map(String).join(".");

    if (path && !Object.hasOwn(fields, path)) {
      fields[path] = issue.message;
    }
  }

  return {
    type: "about:blank",
    title: INVALID_INPUT_TITLE,
    status: BAD_REQUEST_STATUS,
    detail: INVALID_INPUT_DETAIL,
    ...(Object.keys(fields).length > 0 ? { fields } : {}),
  };
}
