import { describe, expect, it } from "vitest";

import type { AuthenticatedUser } from "@/features/auth/types/session";

import { can, cannot } from "./permissions";

const psicopedagoga: AuthenticatedUser = {
  id: "u-1",
  name: "Psicopedagoga Teste",
  email: "psicopedagoga@ifpb.edu.br",
  role: "PSYCHOPEDAGOGUE",
  status: "ACTIVE",
  permissions: ["STUDENTS_VIEW", "STUDENTS_MANAGE", "SCHEDULE_VIEW"],
};

const professor: AuthenticatedUser = {
  id: "u-2",
  name: "Professor Teste",
  email: "professor@ifpb.edu.br",
  role: "TEACHER",
  status: "ACTIVE",
  permissions: ["STUDENTS_VIEW", "SCHEDULE_VIEW"],
};

const aluno: AuthenticatedUser = {
  id: "u-3",
  name: "Aluno Teste",
  email: "aluno@academico.ifpb.edu.br",
  role: "STUDENT",
  status: "ACTIVE",
  permissions: ["STUDENTS_PROFILE_VIEW", "SCHEDULE_VIEW"],
};

const semPermissoes: AuthenticatedUser = {
  id: "u-4",
  name: "Sem Permissoes",
  email: "sem@ifpb.edu.br",
  role: "GUARDIAN",
  status: "ACTIVE",
  permissions: [],
};

describe("can", () => {
  it("retorna verdadeiro quando o usuário possui a permissão", () => {
    expect(can(psicopedagoga, "STUDENTS_VIEW")).toBe(true);
    expect(can(professor, "STUDENTS_VIEW")).toBe(true);
  });

  it("retorna falso quando o usuário não possui a permissão", () => {
    expect(can(psicopedagoga, "TEACHERS_MANAGE")).toBe(false);
    expect(can(professor, "STUDENTS_MANAGE")).toBe(false);
    expect(can(aluno, "STUDENTS_VIEW")).toBe(false);
  });

  it("retorna falso para lista vazia de permissões", () => {
    expect(can(semPermissoes, "STUDENTS_VIEW")).toBe(false);
    expect(can(semPermissoes, "SCHEDULE_VIEW")).toBe(false);
  });
});

describe("cannot", () => {
  it("retorna verdadeiro quando o usuário não possui a permissão", () => {
    expect(cannot(psicopedagoga, "TEACHERS_MANAGE")).toBe(true);
    expect(cannot(aluno, "STUDENTS_VIEW")).toBe(true);
  });

  it("retorna falso quando o usuário possui a permissão", () => {
    expect(cannot(psicopedagoga, "STUDENTS_VIEW")).toBe(false);
    expect(cannot(professor, "SCHEDULE_VIEW")).toBe(false);
  });
});
