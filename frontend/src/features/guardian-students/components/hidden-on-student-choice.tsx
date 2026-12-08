"use client";

import { usePathname } from "next/navigation";
import type { ReactNode } from "react";

import { isStudentChoicePath } from "@/features/guardian-students/lib/student-choice-path";

type HiddenOnStudentChoiceProps = Readonly<{
  children: ReactNode;
}>;

export function HiddenOnStudentChoice({ children }: HiddenOnStudentChoiceProps) {
  return isStudentChoicePath(usePathname()) ? null : children;
}
