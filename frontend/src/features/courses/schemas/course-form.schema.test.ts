import { describe, expect, it } from "vitest";

import { courseFormSchema, courseRequestSchema } from "./course-form.schema";

function fieldErrors(values: unknown) {
  const result = courseFormSchema.safeParse(values);

  return result.success
    ? {}
    : Object.fromEntries(result.error.issues.map((i) => [i.path[0], i.message]));
}

const valid = { code: "TIN", name: "Técnico em Informática", seriesCount: "4" };

describe("courseFormSchema", () => {
  it("accepts valid values and converts the number of series", () => {
    expect(courseFormSchema.parse(valid)).toEqual({
      code: "TIN",
      name: "Técnico em Informática",
      seriesCount: 4,
    });
  });

  it("trims code and name", () => {
    expect(
      courseFormSchema.parse({ ...valid, code: "  TIN ", name: " Informática " }),
    ).toMatchObject({
      code: "TIN",
      name: "Informática",
    });
  });

  it("asks for each empty field", () => {
    expect(fieldErrors({ code: "", name: "", seriesCount: "" })).toEqual({
      code: "Preencha o campo Sigla para salvar o curso.",
      name: "Preencha o campo Nome para salvar o curso.",
      seriesCount: "Preencha o campo Número de séries para salvar o curso.",
    });
  });

  it("treats only spaces as empty", () => {
    expect(fieldErrors({ ...valid, code: "   ", name: "  " })).toEqual({
      code: "Preencha o campo Sigla para salvar o curso.",
      name: "Preencha o campo Nome para salvar o curso.",
    });
  });

  it("limits the code to 10 characters", () => {
    expect(fieldErrors({ ...valid, code: "ABCDEFGHIJ" })).toEqual({});
    expect(fieldErrors({ ...valid, code: "ABCDEFGHIJK" })).toEqual({
      code: "A sigla pode ter até 10 caracteres. Reduza a sigla e salve de novo.",
    });
  });

  it.each(["0", "5", "2.5", "-1", "dois"])("refuses %s series", (seriesCount) => {
    expect(fieldErrors({ ...valid, seriesCount })).toEqual({
      seriesCount: "O número de séries deve ser de 1 a 4. Corrija e salve de novo.",
    });
  });

  it.each(["1", "2", "3", "4", " 3 "])("accepts %s series", (seriesCount) => {
    expect(fieldErrors({ ...valid, seriesCount })).toEqual({});
  });

  it("limits the name to 150 characters", () => {
    expect(fieldErrors({ ...valid, name: "a".repeat(151) })).toEqual({
      name: "O nome pode ter até 150 caracteres. Reduza o nome e salve de novo.",
    });
  });
});

describe("courseRequestSchema", () => {
  it("accepts the values sent by the form", () => {
    expect(courseRequestSchema.parse({ code: "TIN", name: "Informática", seriesCount: 4 })).toEqual(
      {
        code: "TIN",
        name: "Informática",
        seriesCount: 4,
      },
    );
  });

  it("refuses a request without fields", () => {
    expect(courseRequestSchema.safeParse({}).success).toBe(false);
    expect(courseRequestSchema.safeParse(null).success).toBe(false);
  });

  it("refuses series out of range", () => {
    expect(courseRequestSchema.safeParse({ code: "TIN", name: "X", seriesCount: 5 }).success).toBe(
      false,
    );
  });
});
