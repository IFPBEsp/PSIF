import Link from "next/link";

import { EmptyState } from "@/shared/components/empty-state";
import { Button } from "@/shared/components/ui/button";
import { HOME_LABEL, LOGIN_LABEL, systemStates } from "@/shared/lib/system-states";

type NotFoundStateProps = Readonly<{
  loginHref?: string;
  className?: string;
}>;

export function NotFoundState({ loginHref, className }: NotFoundStateProps) {
  return (
    <EmptyState
      headingLevel={1}
      focusTitle
      icon="psif-busca"
      title={systemStates.notFound.title}
      description={systemStates.notFound.message}
      action={
        <Button asChild>
          <Link href={loginHref ?? "/"}>{loginHref ? LOGIN_LABEL : HOME_LABEL}</Link>
        </Button>
      }
      className={className}
    />
  );
}
