import { describe, expect, it } from "vitest";
import { z } from "zod";

import { invalidInputError } from "./invalid-input-error";

const schema = z.object({
  title: z.string().min(1, "Preencha o título.").max(3, "Título longo."),
  items: z.array(z.object({ amount: z.number("Informe o valor.") })),
});

describe("invalidInputError", () => {
  it("turns each field issue into a 400 field error", () => {
    const result = schema.safeParse({ title: "", items: [{ amount: "x" }] });

    expect(result.success).toBe(false);
    expect(invalidInputError(result.error!)).toEqual({
      type: "about:blank",
      title: "Dados inválidos",
      status: 400,
      detail: "Revise os campos destacados e salve de novo.",
      fields: { title: "Preencha o título.", "items.0.amount": "Informe o valor." },
    });
  });

  it("keeps only the first message of each field", () => {
    const strict = z.object({ title: z.string().min(5, "Curto.").regex(/^\d+$/, "Só números.") });
    const result = strict.safeParse({ title: "ab" });

    expect(invalidInputError(result.error!).fields).toEqual({ title: "Curto." });
  });

  it("leaves fields out when the whole input is invalid", () => {
    const result = schema.safeParse(null);

    expect(invalidInputError(result.error!)).not.toHaveProperty("fields");
  });
});
