import { describe, expect, it } from "vitest";

import { sidebarDefaultOpen } from "./sidebar-state";

describe("sidebarDefaultOpen", () => {
  it("follows the choice the user saved on the device", () => {
    expect(sidebarDefaultOpen("true")).toBe(true);
    expect(sidebarDefaultOpen("false")).toBe(false);
  });

  it("leaves the choice to the screen width when nothing valid was saved", () => {
    expect(sidebarDefaultOpen(undefined)).toBeUndefined();
    expect(sidebarDefaultOpen("talvez")).toBeUndefined();
  });
});
