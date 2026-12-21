"use client";

import Link from "next/link";

import { CREATE_STAFF_MEMBER_LABEL } from "@/features/staff/constants/staff-messages";
import { NEW_STAFF_MEMBER_PATH } from "@/features/staff/lib/staff-routes";
import { Button } from "@/shared/components/ui/button";
import { useListHref } from "@/shared/hooks/use-list-href";
import { withListReturn } from "@/shared/lib/list/list-return";

export function CreateStaffMemberButton() {
  const listHref = useListHref();

  return (
    <Button asChild size="screen">
      <Link href={withListReturn(NEW_STAFF_MEMBER_PATH, listHref)}>
        {CREATE_STAFF_MEMBER_LABEL}
      </Link>
    </Button>
  );
}
