import { describe, expect, it } from "vitest";

import {
  ageLabel,
  classLabel,
  difficultiesLabel,
  familyProfileTitle,
  gradeLabel,
  periodLabel,
  relationshipLabel,
} from "./profile-format";

const schoolClass = {
  courseCode: "TIN",
  courseName: "Técnico em Informática",
  grade: 2,
  schoolYear: 2026,
};

describe("profile format", () => {
  it("lists every difficulty separated by comma", () => {
    expect(
      difficultiesLabel([
        { id: "1", name: "Dislexia", description: "" },
        { id: "2", name: "TDAH", description: "" },
      ]),
    ).toBe("Dislexia, TDAH");
  });

  it("shows the student without difficulties as under evaluation", () => {
    expect(difficultiesLabel([])).toBe("Em avaliação");
  });

  it("names the class and the student without one", () => {
    expect(classLabel(schoolClass)).toBe("2º TIN 2026");
    expect(classLabel(null)).toBe("Sem turma");
  });

  it("writes the grade", () => {
    expect(gradeLabel(2)).toBe("2º");
  });

  it("writes the age in singular and plural", () => {
    expect(ageLabel(1)).toBe("1 ano");
    expect(ageLabel(16)).toBe("16 anos");
  });

  it("translates every relationship", () => {
    expect(
      (["MOTHER", "FATHER", "GRANDPARENT", "UNCLE_AUNT", "OTHER"] as const).map(relationshipLabel),
    ).toEqual(["Mãe", "Pai", "Avó ou Avô", "Tia ou Tio", "Outro"]);
  });

  it("writes a period in the Brasília time zone", () => {
    expect(periodLabel("2025-02-01T02:00:00Z", "2025-12-20T12:00:00Z")).toBe(
      "31/01/2025 a 20/12/2025",
    );
  });

  it("names the screen for the student and for the guardian", () => {
    expect(familyProfileTitle("STUDENT")).toBe("Meu perfil");
    expect(familyProfileTitle("GUARDIAN")).toBe("Perfil do aluno");
  });
});
