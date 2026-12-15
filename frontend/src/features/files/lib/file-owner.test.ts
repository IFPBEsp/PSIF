import { describe, expect, it } from "vitest";

import { fileContentPath, parseFileOwner } from "./file-owner";

const OWNER_ID = "4c7b0b1e-6f0e-4b8f-9a3e-2d1f0c9b8a7d";

describe("parseFileOwner", () => {
  it("reads a valid owner", () => {
    const params = new URLSearchParams({ ownerType: "STUDENT_PHOTO", ownerId: OWNER_ID });

    expect(parseFileOwner(params)).toEqual({ ownerType: "STUDENT_PHOTO", ownerId: OWNER_ID });
  });

  it("rejects a malformed owner type or id", () => {
    expect(
      parseFileOwner(new URLSearchParams({ ownerType: "student", ownerId: OWNER_ID })),
    ).toBeNull();
    expect(
      parseFileOwner(new URLSearchParams({ ownerType: "STUDENT_PHOTO", ownerId: "../x" })),
    ).toBeNull();
    expect(parseFileOwner(new URLSearchParams())).toBeNull();
  });
});

describe("fileContentPath", () => {
  it("points to the BFF, never to the storage", () => {
    expect(fileContentPath(OWNER_ID)).toBe(`/api/files/${OWNER_ID}/content`);
  });
});
