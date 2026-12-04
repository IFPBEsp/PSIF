import Link from "next/link";

import type { SessionState } from "@/shared/lib/api/session-state";
import { Button } from "@/shared/components/ui/button";
import { sessionStateContent } from "@/features/auth/lib/session-state-content";

import { LogoutButton } from "./logout-button";

type SessionStateScreenProps = {
  state: SessionState;
  loginHref: string;
};

export function SessionStateScreen({ state, loginHref }: SessionStateScreenProps) {
  const content = sessionStateContent(state);

  return (
    <main className="flex min-h-dvh flex-col items-center justify-center gap-8 px-6 py-12">
      <span className="text-h1 text-primary font-semibold">PSIF</span>
      <section
        aria-labelledby="session-state-title"
        className="flex w-full max-w-md flex-col items-center gap-4 text-center"
      >
        <h1 id="session-state-title" className="text-h2 text-ink-900 font-semibold">
          {content.title}
        </h1>
        <p className="text-body text-ink-700">{content.message}</p>
        {content.action.kind === "login" ? (
          <Button asChild>
            <Link href={loginHref}>{content.action.label}</Link>
          </Button>
        ) : (
          <LogoutButton loginHref={loginHref}>{content.action.label}</LogoutButton>
        )}
      </section>
    </main>
  );
}
