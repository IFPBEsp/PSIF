import { describe, expect, it } from "vitest";

import { isGuardedNavigation } from "./guarded-navigation";

const location = { origin: "http://localhost:3000", pathname: "/items/new", search: "" };

function anchor(attributes: Record<string, string>) {
  const element = {
    getAttribute: (name: string) => attributes[name] ?? null,
    hasAttribute: (name: string) => name in attributes,
    closest: () => element,
  };

  return element as unknown as EventTarget;
}

function click(target: EventTarget | null, overrides: Partial<MouseEvent> = {}) {
  return {
    defaultPrevented: false,
    button: 0,
    metaKey: false,
    ctrlKey: false,
    shiftKey: false,
    altKey: false,
    target,
    ...overrides,
  };
}

describe("isGuardedNavigation", () => {
  it("guards internal links to another page", () => {
    expect(isGuardedNavigation(click(anchor({ href: "/items?status=INACTIVE" })), location)).toBe(
      "/items?status=INACTIVE",
    );
  });

  it("ignores links that open elsewhere or download", () => {
    expect(
      isGuardedNavigation(click(anchor({ href: "/x", target: "_blank" })), location),
    ).toBeNull();
    expect(isGuardedNavigation(click(anchor({ href: "/x", download: "" })), location)).toBeNull();
    expect(
      isGuardedNavigation(click(anchor({ href: "https://ifpb.edu.br" })), location),
    ).toBeNull();
  });

  it("ignores modified clicks, hashes and the current page", () => {
    expect(
      isGuardedNavigation(click(anchor({ href: "/x" }), { ctrlKey: true }), location),
    ).toBeNull();
    expect(isGuardedNavigation(click(anchor({ href: "#campo" })), location)).toBeNull();
    expect(isGuardedNavigation(click(anchor({ href: "/items/new" })), location)).toBeNull();
  });

  it("ignores clicks outside links", () => {
    expect(isGuardedNavigation(click(null), location)).toBeNull();
  });
});
