import { describe, expect, it } from "vitest";

import {
  guardianProfile,
  psychopedagogueProfile,
  studentProfile,
  teacherProfile,
} from "@/test/fixtures/student-profiles";

import { guardianEntries, headerFields, personalFields, schoolFields } from "./profile-fields";

describe("personalFields", () => {
  it("shows every personal field, formatted, to the psychopedagogue and to the student", () => {
    const expected = [
      { label: "Data de nascimento", value: "10/03/2010" },
      { label: "Telefone", value: "(83) 98888-0001" },
      { label: "Endereço", value: "Rua das Flores, 100" },
      { label: "Cidade", value: "Esperança" },
      { label: "E-mail pessoal", value: "joao.pessoal@email.com" },
      { label: "E-mail acadêmico", value: "joao.silva@academico.ifpb.edu.br" },
    ];

    expect(personalFields(psychopedagogueProfile)).toEqual(expected);
    expect(personalFields(studentProfile)).toEqual(expected);
  });

  it("gives the teacher no personal field", () => {
    expect(personalFields(teacherProfile)).toEqual([]);
  });

  it("leaves the academic email out for the guardian", () => {
    const labels = personalFields(guardianProfile).map((field) => field.label);

    expect(labels).toContain("E-mail pessoal");
    expect(labels).not.toContain("E-mail acadêmico");
  });

  it("says when a value was not informed", () => {
    const fields = personalFields({
      ...studentProfile,
      personalData: { ...studentProfile.personalData, phone: null, address: null },
    });

    expect(fields).toContainEqual({ label: "Telefone", value: "Não informado" });
    expect(fields).toContainEqual({ label: "Endereço", value: "Não informado" });
  });
});

describe("schoolFields", () => {
  it("shows course, grade, class and school year", () => {
    expect(schoolFields(teacherProfile.header)).toEqual([
      { label: "Curso", value: "Técnico em Informática" },
      { label: "Série", value: "2º" },
      { label: "Turma", value: "2º TIN 2026" },
      { label: "Ano letivo", value: "2026" },
    ]);
  });

  it("shows only the missing class when there is no enrollment", () => {
    expect(schoolFields({ ...teacherProfile.header, schoolClass: null })).toEqual([
      { label: "Turma", value: "Sem turma" },
    ]);
  });
});

describe("headerFields", () => {
  const schoolAndDifficulties = [
    { label: "Curso", value: "Técnico em Informática" },
    { label: "Série", value: "2º" },
    { label: "Turma", value: "2º TIN 2026" },
    { label: "Dificuldades", value: "Dislexia" },
  ];

  it("shows the age to everyone but the teacher", () => {
    expect(headerFields(teacherProfile)).toEqual(schoolAndDifficulties);

    for (const profile of [psychopedagogueProfile, studentProfile, guardianProfile]) {
      expect(headerFields(profile)).toEqual([
        { label: "Idade", value: "16 anos" },
        ...schoolAndDifficulties,
      ]);
    }
  });
});

describe("guardianEntries", () => {
  it("shows phone and email only to the psychopedagogue", () => {
    expect(guardianEntries(psychopedagogueProfile)).toEqual([
      {
        key: "g1",
        name: "Maria Silva",
        relationship: "Mãe",
        contacts: [
          { label: "Telefone", value: "(83) 99111-0001" },
          { label: "E-mail", value: "maria.silva@email.com" },
        ],
      },
      {
        key: "g2",
        name: "José Silva",
        relationship: "Pai",
        contacts: [
          { label: "Telefone", value: "(83) 99111-0002" },
          { label: "E-mail", value: "Não informado" },
        ],
      },
    ]);
  });

  it("shows only the phone to the student and no contact to the guardian", () => {
    expect(guardianEntries(studentProfile)).toEqual([
      {
        key: "0-Maria Silva",
        name: "Maria Silva",
        relationship: "Mãe",
        contacts: [{ label: "Telefone", value: "(83) 99111-0001" }],
      },
    ]);
    expect(guardianEntries(guardianProfile)).toEqual([
      { key: "0-Maria Silva", name: "Maria Silva", relationship: "Mãe", contacts: [] },
    ]);
  });

  it("gives the teacher no guardian section", () => {
    expect(guardianEntries(teacherProfile)).toBeNull();
  });
});
