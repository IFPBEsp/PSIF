import Link from "next/link";

import { EmptyState } from "@/shared/components/empty-state";
import { Button } from "@/shared/components/ui/button";
import { HOME_LABEL, systemStates } from "@/shared/lib/system-states";

type AccessDeniedStateProps = Readonly<{
  className?: string;
}>;

export function AccessDeniedState({ className }: AccessDeniedStateProps) {
  return (
    <EmptyState
      headingLevel={1}
      focusTitle
      icon="psif-cadeado"
      title={systemStates.accessDenied.title}
      description={systemStates.accessDenied.message}
      action={
        <Button asChild>
          <Link href="/">{HOME_LABEL}</Link>
        </Button>
      }
      className={className}
    />
  );
}
