import type { ReactNode } from "react";

import { PageContainer } from "@/shared/components/layout/page-container";

type StatePageContainerProps = Readonly<{
  children: ReactNode;
}>;

export function StatePageContainer({ children }: StatePageContainerProps) {
  return (
    <PageContainer>
      <div className="mx-auto w-full max-w-(--w-form)">{children}</div>
    </PageContainer>
  );
}
