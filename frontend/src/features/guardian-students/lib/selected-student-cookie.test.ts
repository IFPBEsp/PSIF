import { afterEach, describe, expect, it, vi } from "vitest";

import {
  clearedSelectedStudentCookie,
  readSelectedStudentChoice,
  renewedSelectedStudentCookie,
  SELECTED_STUDENT_MAX_AGE_SECONDS,
  selectedStudentCookie,
  selectedStudentCookieName,
  selectedStudentCookieOnLogin,
} from "./selected-student-cookie";

function reader(value?: string) {
  return {
    get: (name: string) =>
      name === "psif_selected_student" && value !== undefined ? { value } : undefined,
  };
}

describe("selected-student-cookie", () => {
  afterEach(() => {
    vi.unstubAllEnvs();
  });

  it("uses the default cookie name or the configured one", () => {
    expect(selectedStudentCookieName()).toBe("psif_selected_student");

    vi.stubEnv("AUTH_SELECTED_STUDENT_COOKIE_NAME", "aluno_escolhido");

    expect(selectedStudentCookieName()).toBe("aluno_escolhido");
  });

  it("writes the user and the student in an httpOnly lax cookie", () => {
    expect(selectedStudentCookie({ userId: "maria", studentId: "aluno-ana" })).toEqual({
      name: "psif_selected_student",
      value: "maria.aluno-ana",
      options: {
        httpOnly: true,
        secure: false,
        sameSite: "lax",
        path: "/",
        maxAge: SELECTED_STUDENT_MAX_AGE_SECONDS,
      },
    });
  });

  it("marks the cookie secure in production", () => {
    vi.stubEnv("NODE_ENV", "production");

    expect(selectedStudentCookie({ userId: "u", studentId: "s" }).options.secure).toBe(true);
  });

  it("reads back the choice it wrote", () => {
    const cookie = selectedStudentCookie({ userId: "maria", studentId: "aluno-ana" });

    expect(readSelectedStudentChoice(reader(cookie.value))).toEqual({
      userId: "maria",
      studentId: "aluno-ana",
    });
  });

  it("ignores a missing or malformed cookie", () => {
    expect(readSelectedStudentChoice(reader())).toBeNull();
    expect(readSelectedStudentChoice(reader("maria"))).toBeNull();
    expect(readSelectedStudentChoice(reader("maria."))).toBeNull();
    expect(readSelectedStudentChoice(reader("a.b.c"))).toBeNull();
  });

  it("expires the cookie when cleared", () => {
    expect(clearedSelectedStudentCookie()).toMatchObject({ value: "", options: { maxAge: 0 } });
  });

  it("renews only an existing choice", () => {
    expect(renewedSelectedStudentCookie(reader("maria.aluno-ana"))?.value).toBe("maria.aluno-ana");
    expect(renewedSelectedStudentCookie(reader())).toBeNull();
  });

  it("keeps the choice on a login that returns to a screen and clears it otherwise", () => {
    expect(selectedStudentCookieOnLogin("/agenda")).toBeNull();
    expect(selectedStudentCookieOnLogin(undefined)?.options.maxAge).toBe(0);
    expect(selectedStudentCookieOnLogin("")?.options.maxAge).toBe(0);
    expect(selectedStudentCookieOnLogin("//evil.com")?.options.maxAge).toBe(0);
  });
});
