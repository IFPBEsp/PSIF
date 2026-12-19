"use client";

import Link from "next/link";

import { CREATE_COURSE_LABEL } from "@/features/courses/constants/course-messages";
import { NEW_COURSE_PATH } from "@/features/courses/lib/course-routes";
import { Button } from "@/shared/components/ui/button";
import { useListHref } from "@/shared/hooks/use-list-href";
import { withListReturn } from "@/shared/lib/list/list-return";

export function CreateCourseButton() {
  const listHref = useListHref();

  return (
    <Button asChild size="screen">
      <Link href={withListReturn(NEW_COURSE_PATH, listHref)}>{CREATE_COURSE_LABEL}</Link>
    </Button>
  );
}
