"use client";

import { Plus } from "lucide-react";
import Link from "next/link";

import { CREATE_DIFFICULTY_LABEL } from "@/features/difficulties/constants/difficulty-messages";
import { NEW_DIFFICULTY_PATH } from "@/features/difficulties/lib/difficulty-routes";
import { Button } from "@/shared/components/ui/button";
import { useListHref } from "@/shared/hooks/use-list-href";
import { withListReturn } from "@/shared/lib/list/list-return";

export function CreateDifficultyButton() {
  const listHref = useListHref();

  return (
    <Button asChild size="screen">
      <Link href={withListReturn(NEW_DIFFICULTY_PATH, listHref)}>
        <Plus aria-hidden="true" className="size-(--ic-sm)" />
        {CREATE_DIFFICULTY_LABEL}
      </Link>
    </Button>
  );
}
