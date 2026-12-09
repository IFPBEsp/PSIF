import { describe, expect, it } from "vitest";

import { isLoginPath, loginPath, sessionStateContent } from "./session-state-content";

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

  it("returns to the start from the error without login", () => {
    expect(loginPath("/", true)).toBe("/dev-login?next=%2F");
    expect(loginPath("/", false)).toBe("/login?next=%2F");
  });

  it("keeps the query string of the screen the user was on", () => {
    expect(loginPath("/alunos?page=2&q=ana", false)).toBe(
      "/login?next=%2Falunos%3Fpage%3D2%26q%3Dana",
    );
  });

  it("rejects external and protocol-relative targets", () => {
    expect(loginPath("//evil.com", false)).toBe("/login");
    expect(loginPath("/\\evil.com", false)).toBe("/login");
    expect(loginPath("javascript:alert(1)", true)).toBe("/dev-login");
  });

  it("keeps the root as return path, so the guardian returns with the same student", () => {
    expect(loginPath("/", true)).toBe("/dev-login?next=%2F");
  });

  it("omits the return path for invalid values", () => {
    expect(loginPath(undefined, false)).toBe("/login");
    expect(loginPath("https://example.com", false)).toBe("/login");
  });
});

describe("isLoginPath", () => {
  it("recognizes the login route outside dev, with or without query", () => {
    expect(isLoginPath("/login", false)).toBe(true);
    expect(isLoginPath("/login/", false)).toBe(true);
    expect(isLoginPath("/login?next=%2Fstudents", false)).toBe(true);
  });

  it("recognizes the dev login route in dev", () => {
    expect(isLoginPath("/dev-login?next=%2F", true)).toBe(true);
    expect(isLoginPath("/login", true)).toBe(false);
  });

  it("ignores other routes", () => {
    expect(isLoginPath("/", false)).toBe(false);
    expect(isLoginPath("/students", false)).toBe(false);
    expect(isLoginPath("/login-help", false)).toBe(false);
    expect(isLoginPath("/login/extra", false)).toBe(false);
  });
});
