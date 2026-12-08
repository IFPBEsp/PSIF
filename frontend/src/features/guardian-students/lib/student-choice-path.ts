import { STUDENT_CHOICE_PATH } from "@/features/guardian-students/constants/guardian-student.constants";

export function isStudentChoicePath(pathname: string): boolean {
  const [path = ""] = pathname.split(/[?#]/);

  return (path.replace(/\/+$/, "") || "/") === STUDENT_CHOICE_PATH;
}
