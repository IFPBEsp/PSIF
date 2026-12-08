"use client";

import { useCallback, useRef } from "react";

export function useReturnFocus() {
  const returnTargetRef = useRef<HTMLElement | null>(null);

  const rememberFocus = useCallback(() => {
    const active = document.activeElement;
    returnTargetRef.current =
      active instanceof HTMLElement && active !== document.body ? active : null;
  }, []);

  const restoreFocus = useCallback((event: Event) => {
    const target = returnTargetRef.current;
    returnTargetRef.current = null;

    if (target?.isConnected) {
      event.preventDefault();
      target.focus();
    }
  }, []);

  return { rememberFocus, restoreFocus };
}
