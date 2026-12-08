import { describe, expect, it } from "vitest";

import { brDateSchema, optionalPhoneSchema, phoneSchema } from "./field-schemas";

function messages(result: { success: boolean; error?: { issues: { message: string }[] } }) {
  return result.error?.issues.map((issue) => issue.message);
}

describe("brDateSchema", () => {
  it("converts a valid date to ISO", () => {
    expect(brDateSchema.parse("29/02/2028")).toBe("2028-02-29");
  });

  it("accepts the ISO date that comes from the API as the initial value", () => {
    expect(brDateSchema.parse("2010-05-03")).toBe("2010-05-03");
  });

  it("asks for the format when the value is incomplete", () => {
    expect(messages(brDateSchema.safeParse("1/1/2026"))).toEqual([
      "Informe a data no formato dd/mm/aaaa.",
    ]);
  });

  it("says the date does not exist when the format is right", () => {
    expect(messages(brDateSchema.safeParse("31/04/2026"))).toEqual([
      "Esta data não existe. Confira o dia e o mês.",
    ]);
  });
});

describe("phone schemas", () => {
  const message = "Informe o telefone com DDD, no formato (00) 00000-0000 ou (00) 0000-0000.";

  it("keeps only digits for mobile and landline numbers", () => {
    expect(phoneSchema.parse("(83) 99999-1111")).toBe("83999991111");
    expect(phoneSchema.parse("(83) 3222-1111")).toBe("8332221111");
  });

  it("names both formats when the number is incomplete", () => {
    expect(messages(phoneSchema.safeParse("(83) 9999"))).toEqual([message]);
    expect(messages(optionalPhoneSchema.safeParse("(83) 9999"))).toEqual([message]);
  });

  it("turns an empty optional phone into null", () => {
    expect(optionalPhoneSchema.parse("")).toBeNull();
  });
});
