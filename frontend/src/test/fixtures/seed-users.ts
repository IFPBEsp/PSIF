import type { AuthenticatedUser } from "@/features/auth/types/session";
import type { UserRole } from "@/features/auth/types/user-role";

type SeedUser = Pick<AuthenticatedUser, "role" | "permissions">;

const allPermissions = [
  "STUDENTS_LIST",
  "STUDENTS_VIEW",
  "STUDENTS_CREATE",
  "STUDENTS_UPDATE",
  "STUDENTS_CHANGE_STATUS",
  "STUDENTS_MANAGE_GUARDIANS",
  "STUDENTS_MANAGE_AUTHORIZATION",
  "STUDENTS_PRINT_RECORD",
  "TEACHERS_VIEW",
  "TEACHERS_CREATE",
  "TEACHERS_UPDATE",
  "TEACHERS_CHANGE_STATUS",
  "COURSES_VIEW",
  "COURSES_CREATE",
  "COURSES_UPDATE",
  "COURSES_CHANGE_STATUS",
  "DIFFICULTIES_VIEW",
  "DIFFICULTIES_CREATE",
  "DIFFICULTIES_UPDATE",
  "DIFFICULTIES_CHANGE_STATUS",
  "STAFF_VIEW",
  "STAFF_CREATE",
  "STAFF_UPDATE",
  "STAFF_CHANGE_STATUS",
  "CLASSES_VIEW",
  "CLASSES_CREATE",
  "CLASSES_UPDATE",
  "CLASSES_CHANGE_STATUS",
  "CLASS_ASSIGNMENTS_MANAGE",
  "USERS_RESET_PASSWORD",
  "CHARACTERISTICS_VIEW",
  "CHARACTERISTICS_UPDATE",
  "CHARACTERISTICS_VIEW_HISTORY",
];

export const seedUsers: Readonly<Record<UserRole, SeedUser>> = {
  PSYCHOPEDAGOGUE: { role: "PSYCHOPEDAGOGUE", permissions: allPermissions },
  TEACHER: {
    role: "TEACHER",
    permissions: ["STUDENTS_LIST", "STUDENTS_VIEW", "CLASSES_VIEW", "CHARACTERISTICS_VIEW"],
  },
  STUDENT: { role: "STUDENT", permissions: ["STUDENTS_VIEW"] },
  GUARDIAN: { role: "GUARDIAN", permissions: ["STUDENTS_VIEW"] },
};
