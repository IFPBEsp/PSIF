import Link from "next/link";

import { EmptyState } from "@/shared/components/empty-state";
import { Button } from "@/shared/components/ui/button";

type AccessDeniedStateProps = Readonly<{
  className?: string;
}>;

export function AccessDeniedState({ className }: AccessDeniedStateProps) {
  return (
    <EmptyState
      headingLevel={1}
      icon="psif-cadeado"
      title="Acesso negado"
      description="Você não tem acesso a esta tela."
      action={
        <Button asChild>
          <Link href="/">Voltar ao Início</Link>
        </Button>
      }
      className={className}
    />
  );
}
