import { describe, expect, it, vi } from "vitest";

import type { ApiError } from "@/shared/lib/api/api-error";

import { applyApiError } from "./apply-api-error";

type Values = {
  code: string;
  name: string;
  contacts: { phone: string }[];
  address: { city: string };
};

const values: Values = {
  code: "",
  name: "",
  contacts: [{ phone: "" }],
  address: { city: "" },
};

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
      { values },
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
      values,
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
      { values },
    );

    expect(message).toBe("Outro problema.");
    expect(setError).toHaveBeenCalledTimes(1);
  });

  it("matches nested and indexed backend fields", () => {
    const setError = vi.fn();
    const message = applyApiError<Values>(
      {
        ...baseError,
        fields: { "contacts[0].phone": "Telefone inválido", "address.city": "Cidade obrigatória" },
      },
      setError,
      { values },
    );

    expect(message).toBeNull();
    expect(setError).toHaveBeenNthCalledWith(
      1,
      "contacts.0.phone",
      { type: "server", message: "Telefone inválido" },
      { shouldFocus: true },
    );
    expect(setError).toHaveBeenNthCalledWith(
      2,
      "address.city",
      { type: "server", message: "Cidade obrigatória" },
      { shouldFocus: false },
    );
  });

  it("does not match paths missing from the form values", () => {
    const setError = vi.fn();
    const message = applyApiError<Values>(
      { ...baseError, fields: { "contacts[3].phone": "Telefone inválido", toString: "Outro." } },
      setError,
      { values },
    );

    expect(message).toBe("Telefone inválido Outro.");
    expect(setError).not.toHaveBeenCalled();
  });

  it("returns the detail when there are no field errors", () => {
    const message = applyApiError<Values>(
      { ...baseError, status: 422, detail: "Este registro tem itens vinculados ativos." },
      vi.fn(),
      { values },
    );

    expect(message).toBe("Este registro tem itens vinculados ativos.");
  });
});
