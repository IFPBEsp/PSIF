import { Plus } from "lucide-react";
import Link from "next/link";

import { CREATE_DIFFICULTY_LABEL } from "@/features/difficulties/constants/difficulty-messages";
import { NEW_DIFFICULTY_PATH } from "@/features/difficulties/lib/difficulty-routes";
import { Button } from "@/shared/components/ui/button";

export function CreateDifficultyButton() {
  return (
    <Button asChild size="screen">
      <Link href={NEW_DIFFICULTY_PATH}>
        <Plus aria-hidden="true" className="size-(--ic-sm)" />
        {CREATE_DIFFICULTY_LABEL}
      </Link>
    </Button>
  );
}
