import { can } from "@/features/auth/lib/permissions";
import type { AuthenticatedUser } from "@/features/auth/types/session";
import { userRoles, type UserRole } from "@/features/auth/types/user-role";

export type RouteAccessRule = {
  pattern: string;
  permission?: string;
  roles?: readonly UserRole[];
};

type CrudPermissions = {
  list: string;
  view: string;
  create: string;
  update: string;
};

const STAFF_ROLES: readonly UserRole[] = ["PSYCHOPEDAGOGUE", "TEACHER"];

const DYNAMIC_SEGMENT = /^\[.+\]$/;

function crudRules(
  base: string,
  permissions: CrudPermissions,
  roles: readonly UserRole[] = STAFF_ROLES,
  viewRoles: readonly UserRole[] = roles,
): RouteAccessRule[] {
  return [
    { pattern: base, permission: permissions.list, roles },
    { pattern: `${base}/new`, permission: permissions.create, roles },
    { pattern: `${base}/[id]`, permission: permissions.view, roles: viewRoles },
    { pattern: `${base}/[id]/edit`, permission: permissions.update, roles },
  ];
}

export const routeAccessRules: readonly RouteAccessRule[] = [
  ...crudRules(
    "/students",
    {
      list: "STUDENTS_LIST",
      view: "STUDENTS_VIEW",
      create: "STUDENTS_CREATE",
      update: "STUDENTS_UPDATE",
    },
    STAFF_ROLES,
    userRoles,
  ),
  { pattern: "/students/[id]/[tab]", permission: "STUDENTS_VIEW", roles: STAFF_ROLES },
  ...crudRules("/classes", {
    list: "CLASSES_VIEW",
    view: "CLASSES_VIEW",
    create: "CLASSES_CREATE",
    update: "CLASSES_UPDATE",
  }),
  ...crudRules("/teachers", {
    list: "TEACHERS_VIEW",
    view: "TEACHERS_VIEW",
    create: "TEACHERS_CREATE",
    update: "TEACHERS_UPDATE",
  }),
  ...crudRules("/difficulties", {
    list: "DIFFICULTIES_VIEW",
    view: "DIFFICULTIES_VIEW",
    create: "DIFFICULTIES_CREATE",
    update: "DIFFICULTIES_UPDATE",
  }),
  ...crudRules("/courses", {
    list: "COURSES_VIEW",
    view: "COURSES_VIEW",
    create: "COURSES_CREATE",
    update: "COURSES_UPDATE",
  }),
  ...crudRules("/staff", {
    list: "STAFF_VIEW",
    view: "STAFF_VIEW",
    create: "STAFF_CREATE",
    update: "STAFF_UPDATE",
  }),
  { pattern: "/profile", roles: ["STUDENT", "GUARDIAN"], permission: "STUDENTS_VIEW" },
];

function segmentsOf(path: string): string[] {
  const [withoutQuery = ""] = path.split(/[?#]/);

  return withoutQuery.split("/").filter(Boolean);
}

function matchScore(rule: RouteAccessRule, pathSegments: readonly string[]): number | undefined {
  const ruleSegments = segmentsOf(rule.pattern);

  if (ruleSegments.length > pathSegments.length) {
    return undefined;
  }

  let literalSegments = 0;

  for (const [index, ruleSegment] of ruleSegments.entries()) {
    if (DYNAMIC_SEGMENT.test(ruleSegment)) {
      continue;
    }

    if (ruleSegment !== pathSegments[index]) {
      return undefined;
    }

    literalSegments += 1;
  }

  return ruleSegments.length * (pathSegments.length + 1) + literalSegments;
}

export function findRouteAccessRule(
  pathname: string,
  rules: readonly RouteAccessRule[] = routeAccessRules,
): RouteAccessRule | undefined {
  const pathSegments = segmentsOf(pathname);
  let bestRule: RouteAccessRule | undefined;
  let bestScore = -1;

  for (const rule of rules) {
    const score = matchScore(rule, pathSegments);

    if (score !== undefined && score > bestScore) {
      bestRule = rule;
      bestScore = score;
    }
  }

  return bestRule;
}

export function canAccessRoute(
  user: Pick<AuthenticatedUser, "role" | "permissions">,
  pathname: string,
  rules: readonly RouteAccessRule[] = routeAccessRules,
): boolean {
  const rule = findRouteAccessRule(pathname, rules);

  if (!rule) {
    return true;
  }

  if (rule.roles && !rule.roles.some((role) => role === user.role)) {
    return false;
  }

  return rule.permission === undefined || can(user, rule.permission);
}
