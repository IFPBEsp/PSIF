import type { UserRole } from "@/features/auth/types/user-role";
import { OWN_PROFILE_PATH } from "@/features/student-profile/lib/profile-routes";

export type ProfileBase = "students" | "profile";

export type ProfileTab = {
  id: string;
  label: string;
  segment: string | null;
  roles: readonly UserRole[];
  bases: readonly ProfileBase[];
};

export type ProfileTabLink = {
  label: string;
  href: string;
};

export const profileTabs: readonly ProfileTab[] = [
  {
    id: "data",
    label: "Dados pessoais e escolares",
    segment: null,
    roles: ["PSYCHOPEDAGOGUE", "TEACHER", "STUDENT", "GUARDIAN"],
    bases: ["students", "profile"],
  },
];

export function tabsFor(
  role: string,
  basePath: string,
  tabs: readonly ProfileTab[] = profileTabs,
): ProfileTabLink[] {
  const base: ProfileBase = basePath === OWN_PROFILE_PATH ? "profile" : "students";

  return tabs
    .filter((tab) => tab.roles.some((tabRole) => tabRole === role) && tab.bases.includes(base))
    .map((tab) => ({
      label: tab.label,
      href: tab.segment === null ? basePath : `${basePath}/${tab.segment}`,
    }));
}
