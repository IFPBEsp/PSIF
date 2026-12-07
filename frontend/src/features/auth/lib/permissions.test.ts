import { describe, expect, it } from "vitest";

import type { AuthenticatedUser } from "@/features/auth/types/session";

import { can, cannot } from "./permissions";

const psicopedagoga: AuthenticatedUser = {
  id: "u-1",
  name: "Psicopedagoga Teste",
  email: "psicopedagoga@ifpb.edu.br",
  role: "PSYCHOPEDAGOGUE",
  status: "ACTIVE",
  permissions: ["STUDENTS_VIEW", "STUDENTS_LIST", "TEACHERS_UPDATE"],
};

const professor: AuthenticatedUser = {
  id: "u-2",
  name: "Professor Teste",
  email: "professor@ifpb.edu.br",
  role: "TEACHER",
  status: "ACTIVE",
  permissions: ["STUDENTS_LIST", "STUDENTS_VIEW", "CLASSES_VIEW", "CHARACTERISTICS_VIEW"],
};

const aluno: AuthenticatedUser = {
  id: "u-3",
  name: "Aluno Teste",
  email: "aluno@academico.ifpb.edu.br",
  role: "STUDENT",
  status: "ACTIVE",
  permissions: ["STUDENTS_VIEW"],
};

const semPermissoes: AuthenticatedUser = {
  id: "u-4",
  name: "Sem Permissoes",
  email: "sem@ifpb.edu.br",
  role: "GUARDIAN",
  status: "AWAITING_FIRST_ACCESS",
  permissions: [],
};

describe("can", () => {
  it("retorna verdadeiro quando o usuário possui a permissão", () => {
    expect(can(psicopedagoga, "STUDENTS_LIST")).toBe(true);
    expect(can(professor, "STUDENTS_LIST")).toBe(true);
    expect(can(aluno, "STUDENTS_VIEW")).toBe(true);
  });

  it("retorna falso quando o usuário não possui a permissão", () => {
    expect(can(psicopedagoga, "TEACHERS_CHANGE_STATUS")).toBe(false);
    expect(can(professor, "STUDENTS_CREATE")).toBe(false);
    expect(can(aluno, "STUDENTS_LIST")).toBe(false);
  });

  it("retorna falso para lista vazia de permissões", () => {
    expect(can(semPermissoes, "STUDENTS_VIEW")).toBe(false);
    expect(can(semPermissoes, "TEACHERS_CHANGE_STATUS")).toBe(false);
  });
});

describe("cannot", () => {
  it("retorna verdadeiro quando o usuário não possui a permissão", () => {
    expect(cannot(professor, "STUDENTS_CREATE")).toBe(true);
    expect(cannot(aluno, "STUDENTS_LIST")).toBe(true);
  });

  it("retorna falso quando o usuário possui a permissão", () => {
    expect(cannot(psicopedagoga, "STUDENTS_VIEW")).toBe(false);
    expect(cannot(professor, "CLASSES_VIEW")).toBe(false);
  });
});
