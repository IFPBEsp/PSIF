export const userRoles = ["PSYCHOPEDAGOGUE", "TEACHER", "STUDENT", "GUARDIAN"] as const;

export type UserRole = (typeof userRoles)[number];
