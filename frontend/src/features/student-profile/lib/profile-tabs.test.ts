import { describe, expect, it } from "vitest";

import { profileTabs, tabsFor, type ProfileTab } from "./profile-tabs";

const DATA_TAB_LABEL = "Dados pessoais e escolares";

const guidanceTab: ProfileTab = {
  id: "guidance",
  label: "Orientações",
  segment: "guidance",
  roles: ["PSYCHOPEDAGOGUE", "TEACHER"],
  bases: ["students"],
};

const planningTab: ProfileTab = {
  id: "planning",
  label: "Planejamento semanal",
  segment: "planning",
  roles: ["PSYCHOPEDAGOGUE", "STUDENT", "GUARDIAN"],
  bases: ["students", "profile"],
};

function labels(items: readonly { label: string }[]) {
  return items.map((item) => item.label);
}

describe("tabsFor", () => {
  it("gives every profile only the delivered data tab, at the base address", () => {
    for (const role of ["PSYCHOPEDAGOGUE", "TEACHER"]) {
      expect(tabsFor(role, "/students/7")).toEqual([
        { label: DATA_TAB_LABEL, href: "/students/7" },
      ]);
    }

    for (const role of ["STUDENT", "GUARDIAN"]) {
      expect(tabsFor(role, "/profile")).toEqual([{ label: DATA_TAB_LABEL, href: "/profile" }]);
    }
  });

  it("adds a new tab only for its profiles, without changing the others", () => {
    const tabs = [...profileTabs, guidanceTab];

    expect(tabsFor("TEACHER", "/students/7", tabs)).toEqual([
      { label: DATA_TAB_LABEL, href: "/students/7" },
      { label: "Orientações", href: "/students/7/guidance" },
    ]);
    expect(labels(tabsFor("STUDENT", "/profile", tabs))).toEqual([DATA_TAB_LABEL]);
  });

  it("hides a tab where its route does not exist", () => {
    const tabs = [...profileTabs, { ...planningTab, bases: ["profile"] as const }];

    expect(labels(tabsFor("STUDENT", "/profile", tabs))).toContain("Planejamento semanal");
    expect(labels(tabsFor("STUDENT", "/students/7", tabs))).toEqual([DATA_TAB_LABEL]);
  });

  it("shows nothing for an unknown profile", () => {
    expect(tabsFor("UNKNOWN", "/profile")).toEqual([]);
  });
});
