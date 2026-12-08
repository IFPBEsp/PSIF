import type { ReactNode } from "react";

import { PsifSymbol } from "@/shared/components/psif-symbol";

type PublicStateShellProps = Readonly<{
  children: ReactNode;
}>;

export function PublicStateShell({ children }: PublicStateShellProps) {
  return (
    <main className="flex min-h-dvh flex-col items-center justify-center gap-8 px-(--page-pad) py-12">
      <div className="flex items-center gap-3">
        <PsifSymbol decorative />
        <span className="text-h1 text-primary font-semibold">PSIF</span>
      </div>
      <div className="w-full max-w-(--w-form)">{children}</div>
    </main>
  );
}
