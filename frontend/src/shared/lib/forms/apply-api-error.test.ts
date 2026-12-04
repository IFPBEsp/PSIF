import { describe, expect, it, vi } from "vitest";

import type { ApiError } from "@/shared/lib/api/api-error";

import { applyApiError } from "./apply-api-error";

type Values = { code: string; name: string };

const baseError: ApiError = {
  type: "about:blank",
  title: "Dados inválidos",
  status: 400,
  detail: "Verifique os campos informados.",
};

describe("applyApiError", () => {
  it("sets known field errors and focuses the first one", () => {
    const setError = vi.fn();
    const message = applyApiError<Values>(
      { ...baseError, fields: { code: "Sigla repetida", name: "Nome obrigatório" } },
      setError,
      { fields: ["code", "name"] },
    );

    expect(message).toBeNull();
    expect(setError).toHaveBeenNthCalledWith(
      1,
      "code",
      { type: "server", message: "Sigla repetida" },
      { shouldFocus: true },
    );
    expect(setError).toHaveBeenNthCalledWith(
      2,
      "name",
      { type: "server", message: "Nome obrigatório" },
      { shouldFocus: false },
    );
  });

  it("maps backend field names", () => {
    const setError = vi.fn();

    applyApiError<Values>({ ...baseError, fields: { courseCode: "Sigla repetida" } }, setError, {
      fields: ["code", "name"],
      fieldMap: { courseCode: "code" },
    });

    expect(setError).toHaveBeenCalledWith(
      "code",
      { type: "server", message: "Sigla repetida" },
      { shouldFocus: true },
    );
  });

  it("returns unmatched field messages as a general error", () => {
    const setError = vi.fn();
    const message = applyApiError<Values>(
      { ...baseError, fields: { code: "Sigla repetida", other: "Outro problema." } },
      setError,
      { fields: ["code", "name"] },
    );

    expect(message).toBe("Outro problema.");
    expect(setError).toHaveBeenCalledTimes(1);
  });

  it("returns the detail when there are no field errors", () => {
    const message = applyApiError<Values>(
      { ...baseError, status: 422, detail: "Este registro tem itens vinculados ativos." },
      vi.fn(),
      { fields: ["code", "name"] },
    );

    expect(message).toBe("Este registro tem itens vinculados ativos.");
  });
});
