import { describe, expect, it } from "vitest";

import { roleLabel, userDisplayRole } from "./identity";

describe("identity", () => {
  it("translates the known roles", () => {
    expect(roleLabel("PSYCHOPEDAGOGUE")).toBe("Psicopedagoga");
    expect(roleLabel("TEACHER")).toBe("Professor");
    expect(roleLabel("STUDENT")).toBe("Aluno");
    expect(roleLabel("GUARDIAN")).toBe("Responsável");
  });

  it("keeps unknown roles unchanged", () => {
    expect(roleLabel("COORDINATOR")).toBe("COORDINATOR");
  });

  it("prefers the job title when present", () => {
    expect(userDisplayRole({ role: "PSYCHOPEDAGOGUE", jobTitle: "Psicopedagoga" })).toBe(
      "Psicopedagoga",
    );
    expect(userDisplayRole({ role: "PSYCHOPEDAGOGUE", jobTitle: "  " })).toBe("Psicopedagoga");
  });
});
