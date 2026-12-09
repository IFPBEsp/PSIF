"use client";

import { useEffect } from "react";

import { ErrorState } from "@/shared/components/error-state";
import { StatePageContainer } from "@/shared/components/layout/state-page-container";

type AdminErrorProps = Readonly<{
  error: Error & { digest?: string };
  reset: () => void;
}>;

export default function AdminError({ error, reset }: AdminErrorProps) {
  useEffect(() => {
    console.error(error);
  }, [error]);

  return (
    <StatePageContainer>
      <ErrorState error={error} reset={reset} />
    </StatePageContainer>
  );
}
