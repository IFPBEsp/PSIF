import Link from "next/link";

import { Button } from "@/shared/components/ui/button";
import type { SessionState } from "@/shared/lib/api/session-state";
import { sessionStateContent } from "@/features/auth/lib/session-state-content";

import { LogoutButton } from "./logout-button";

type SessionStatePanelProps = {
  state: SessionState;
  loginHref: string;
};

export function SessionStatePanel({ state, loginHref }: SessionStatePanelProps) {
  const content = sessionStateContent(state);

  return (
    <section
      aria-labelledby="session-state-title"
      className="flex flex-1 flex-col items-center justify-center gap-4 px-6 py-12 text-center"
    >
      <h1 id="session-state-title" className="text-h2 text-ink-900 font-semibold">
        {content.title}
      </h1>
      <p className="text-body text-ink-700 max-w-md">{content.message}</p>
      {content.action.kind === "login" ? (
        <Button asChild>
          <Link href={loginHref}>{content.action.label}</Link>
        </Button>
      ) : (
        <LogoutButton loginHref={loginHref}>{content.action.label}</LogoutButton>
      )}
    </section>
  );
}
