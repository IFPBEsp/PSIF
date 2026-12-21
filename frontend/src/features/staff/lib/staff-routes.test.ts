import { describe, expect, it } from "vitest";

import { editStaffMemberPath, isStaffMemberId } from "./staff-routes";

describe("isStaffMemberId", () => {
  it("accepts seed ids and random uuids", () => {
    expect(isStaffMemberId("10000000-0000-0000-0000-000000000002")).toBe(true);
    expect(isStaffMemberId("3f2b8c1e-9a4d-4e7b-8c2a-1d5e6f7a8b9c")).toBe(true);
  });

  it("refuses anything else", () => {
    expect(isStaffMemberId("../users")).toBe(false);
    expect(isStaffMemberId(undefined)).toBe(false);
    expect(isStaffMemberId("")).toBe(false);
  });
});

describe("editStaffMemberPath", () => {
  it("builds the edit route", () => {
    expect(editStaffMemberPath("10000000-0000-0000-0000-000000000002")).toBe(
      "/staff/10000000-0000-0000-0000-000000000002/edit",
    );
  });
});
