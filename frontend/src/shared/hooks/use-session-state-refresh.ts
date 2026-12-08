"use client";

import { useRouter } from "next/navigation";
import { useCallback } from "react";

import { endsSession } from "@/shared/lib/api/session-state";

export function useSessionStateRefresh() {
  const router = useRouter();

  return useCallback(
    (error: unknown) => {
      if (endsSession(error)) {
        router.refresh();
      }
    },
    [router],
  );
}
