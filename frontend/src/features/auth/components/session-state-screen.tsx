import { PublicStateShell } from "@/shared/components/layout/public-state-shell";
import type { SessionState } from "@/shared/lib/api/session-state";

import { SessionStatePanel } from "./session-state-panel";

type SessionStateScreenProps = {
  state: SessionState;
  loginHref: string;
  logoutHref: string;
};

export function SessionStateScreen({ state, loginHref, logoutHref }: SessionStateScreenProps) {
  return (
    <PublicStateShell>
      <SessionStatePanel
        state={state}
        loginHref={loginHref}
        logoutHref={logoutHref}
        className="p-0"
      />
    </PublicStateShell>
  );
}
