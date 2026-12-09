import Link from "next/link";

import { EmptyState } from "@/shared/components/empty-state";
import { Button } from "@/shared/components/ui/button";
import { systemStates } from "@/shared/lib/system-states";

type UnavailableStateProps = Readonly<{
  className?: string;
}>;

export function UnavailableState({ className }: UnavailableStateProps) {
  return (
    <EmptyState
      headingLevel={1}
      focusTitle
      icon="psif-notificacoes"
      title={systemStates.unavailable.title}
      description={systemStates.unavailable.message}
      action={
        <Button asChild>
          <Link href="/notifications">Voltar às notificações</Link>
        </Button>
      }
      className={className}
    />
  );
}
