import type { ZodError } from "zod";

import type { ApiError } from "@/shared/lib/api/api-error";

export function invalidInputError(error: ZodError): ApiError {
  const fields: Record<string, string> = {};

  for (const issue of error.issues) {
    const field = issue.path[0];
    if (typeof field === "string" && !(field in fields)) {
      fields[field] = issue.message;
    }
  }

  return {
    type: "about:blank",
    title: "Dados inválidos",
    status: 400,
    detail: "Revise os campos destacados e tente novamente.",
    fields,
  };
}
