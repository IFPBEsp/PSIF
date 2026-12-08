import { describe, expect, it } from "vitest";

import { isStudentChoicePath } from "./student-choice-path";

describe("isStudentChoicePath", () => {
  it("recognizes the start screen where the student list is shown", () => {
    expect(isStudentChoicePath("/")).toBe(true);
    expect(isStudentChoicePath("/?origem=menu")).toBe(true);
  });

  it("rejects the other screens", () => {
    expect(isStudentChoicePath("/profile")).toBe(false);
    expect(isStudentChoicePath("/profile/")).toBe(false);
  });
});
