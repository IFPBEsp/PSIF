import Link from "next/link";

import { EndSessionOnMount } from "@/features/auth/components/end-session-on-mount";
import { sessionStateContent } from "@/features/auth/lib/session-state-content";
import { EmptyState } from "@/shared/components/empty-state";
import { Button } from "@/shared/components/ui/button";
import type { SessionState } from "@/shared/lib/api/session-state";
import { cn } from "@/shared/lib/cn";

import { LogoutButton } from "./logout-button";

type SessionStatePanelProps = {
  state: SessionState;
  loginHref: string;
  logoutHref: string;
  className?: string;
};

export function SessionStatePanel({
  state,
  loginHref,
  logoutHref,
  className,
}: SessionStatePanelProps) {
  const content = sessionStateContent(state);

  return (
    <div className={cn("flex flex-1 flex-col justify-center p-4", className)}>
      {state === "access-disabled" ? <EndSessionOnMount /> : null}
      <EmptyState
        headingLevel={1}
        focusTitle
        icon="psif-cadeado"
        title={content.title}
        description={content.message}
        action={
          content.action.kind === "login" ? (
            <Button asChild>
              <Link href={loginHref}>{content.action.label}</Link>
            </Button>
          ) : (
            <LogoutButton loginHref={logoutHref}>{content.action.label}</LogoutButton>
          )
        }
      />
    </div>
  );
}
