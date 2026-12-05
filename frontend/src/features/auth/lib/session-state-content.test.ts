import { describe, expect, it } from "vitest";

import { loginPath, sessionStateContent } from "./session-state-content";

describe("sessionStateContent", () => {
  it("uses the T26 text for the session ended state", () => {
    expect(sessionStateContent("session-ended")).toEqual({
      title: "Sessão encerrada",
      message: "Sua sessão foi encerrada. Entre de novo para continuar.",
      action: { label: "Entrar", kind: "login" },
    });
  });

  it("uses the T26 text for the access disabled state", () => {
    expect(sessionStateContent("access-disabled")).toEqual({
      title: "Acesso desativado",
      message: "Seu acesso foi desativado. Procure a psicopedagoga.",
      action: { label: "Sair", kind: "logout" },
    });
  });

  it("describes the pending first access", () => {
    expect(sessionStateContent("first-access-required")).toMatchObject({
      action: { label: "Sair", kind: "logout" },
    });
  });
});

describe("loginPath", () => {
  it("points to the dev login in dev", () => {
    expect(loginPath("/alunos", true)).toBe("/dev-login?next=%2Falunos");
  });

  it("points to the real login outside dev", () => {
    expect(loginPath("/alunos", false)).toBe("/login?next=%2Falunos");
  });

  it("omits the return path for the root and invalid values", () => {
    expect(loginPath("/", true)).toBe("/dev-login");
    expect(loginPath(undefined, false)).toBe("/login");
    expect(loginPath("https://example.com", false)).toBe("/login");
  });
});
