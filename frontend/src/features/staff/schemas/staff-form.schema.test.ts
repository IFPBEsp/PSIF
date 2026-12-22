import { describe, expect, it } from "vitest";

import {
  createStaffMemberSchema,
  editStaffMemberFormSchema,
  updateStaffMemberSchema,
} from "./staff-form.schema";

function fieldErrors(values: unknown) {
  const result = createStaffMemberSchema.safeParse(values);

  return result.success
    ? {}
    : Object.fromEntries(result.error.issues.map((i) => [i.path[0], i.message]));
}

const valid = {
  name: "Carla Mendes",
  jobTitle: "Assistente estudantil",
  email: "carla@ifpb.edu.br",
  password: "provisoria1",
};

const PASSWORD_RULE =
  "A senha deve ter no mínimo 8 caracteres, com letras e números. Corrija e salve de novo.";
const DOMAIN_RULE = "Use um e-mail institucional com o domínio @ifpb.edu.br.";

describe("createStaffMemberSchema", () => {
  it("accepts valid values, trims the texts and lowercases the e-mail", () => {
    expect(
      createStaffMemberSchema.parse({
        ...valid,
        name: " Carla Mendes ",
        jobTitle: " Assistente estudantil ",
        email: " Carla@IFPB.edu.br ",
      }),
    ).toEqual(valid);
  });

  it("keeps the password exactly as typed", () => {
    expect(createStaffMemberSchema.parse({ ...valid, password: " senha 123 " }).password).toBe(
      " senha 123 ",
    );
  });

  it("asks for each empty field", () => {
    expect(fieldErrors({ name: " ", jobTitle: "", email: "", password: "" })).toEqual({
      name: "Preencha o campo Nome para salvar a pessoa.",
      jobTitle: "Preencha o campo Cargo para salvar a pessoa.",
      email: "Preencha o campo E-mail institucional para salvar a pessoa.",
      password: "Preencha o campo Senha provisória para salvar a pessoa.",
    });
  });

  it.each([
    "carla@gmail.com",
    "carla@academico.ifpb.edu.br",
    "carla",
    "@ifpb.edu.br",
    "a@b@ifpb.edu.br",
  ])("refuses the e-mail %s", (email) => {
    expect(fieldErrors({ ...valid, email })).toEqual({ email: DOMAIN_RULE });
  });

  it.each(["abc12", "abcdefgh", "12345678"])("refuses the password %s", (password) => {
    expect(fieldErrors({ ...valid, password })).toEqual({ password: PASSWORD_RULE });
  });

  it("limits name and job title", () => {
    expect(fieldErrors({ ...valid, name: "a".repeat(151), jobTitle: "b".repeat(101) })).toEqual({
      name: "O nome pode ter até 150 caracteres. Reduza o nome e salve de novo.",
      jobTitle: "O cargo pode ter até 100 caracteres. Reduza o cargo e salve de novo.",
    });
  });
});

describe("updateStaffMemberSchema", () => {
  it("has no password field", () => {
    expect(updateStaffMemberSchema.parse({ ...valid, password: "ignorada1" })).not.toHaveProperty(
      "password",
    );
  });
});

describe("editStaffMemberFormSchema", () => {
  it("ignores the empty password field of the edit form", () => {
    expect(editStaffMemberFormSchema.parse({ ...valid, password: "" })).toEqual({
      ...valid,
      password: "",
    });
  });
});
