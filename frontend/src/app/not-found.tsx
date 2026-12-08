import { isDevEnvironment } from "@/config/app.config";
import { loginPath } from "@/features/auth/lib/session-state-content";
import { PublicStateShell } from "@/shared/components/layout/public-state-shell";
import { NotFoundState } from "@/shared/components/not-found-state";

export default function NotFound() {
  return (
    <PublicStateShell>
      <NotFoundState loginHref={loginPath(undefined, isDevEnvironment())} />
    </PublicStateShell>
  );
}
