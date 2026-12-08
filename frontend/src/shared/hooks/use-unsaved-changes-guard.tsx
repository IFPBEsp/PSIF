"use client";

import { useRouter } from "next/navigation";
import { useCallback, useEffect, useRef, useState } from "react";

import { ConfirmDialog } from "@/shared/components/confirm-dialog";
import { isGuardedNavigation } from "@/shared/lib/forms/guarded-navigation";

type PendingNavigation = { kind: "href"; href: string } | { kind: "back" };

const DEFAULT_MESSAGE = "Você tem alterações não salvas. Se sair agora, elas serão perdidas.";
const GUARD_STATE_KEY = "__psifUnsavedChangesGuard";

function isOnGuardEntry() {
  const state: unknown = window.history.state;
  return typeof state === "object" && state !== null && GUARD_STATE_KEY in state;
}

function hasPreviousEntry() {
  const navigation = (window as Window & { navigation?: { canGoBack?: boolean } }).navigation;

  if (typeof navigation?.canGoBack === "boolean") {
    return navigation.canGoBack;
  }

  return window.history.length > 1;
}

function pushGuardEntry() {
  window.history.pushState(
    { ...window.history.state, [GUARD_STATE_KEY]: true },
    "",
    window.location.href,
  );
}

type UnsavedChangesGuardOptions = {
  message?: string;
};

export function useUnsavedChangesGuard(
  when: boolean,
  { message = DEFAULT_MESSAGE }: UnsavedChangesGuardOptions = {},
) {
  const router = useRouter();
  const [pending, setPending] = useState<PendingNavigation | null>(null);
  const bypassRef = useRef(false);
  const removalTimerRef = useRef<number | undefined>(undefined);

  useEffect(() => {
    if (!when) {
      return;
    }

    window.clearTimeout(removalTimerRef.current);
    bypassRef.current = false;

    const guardsBack = isOnGuardEntry() || hasPreviousEntry();

    if (guardsBack && !isOnGuardEntry()) {
      pushGuardEntry();
    }

    function handleBeforeUnload(event: BeforeUnloadEvent) {
      if (bypassRef.current) {
        return;
      }

      event.preventDefault();
      event.returnValue = "";
    }

    function handleClick(event: MouseEvent) {
      if (bypassRef.current) {
        return;
      }

      const href = isGuardedNavigation(event, window.location);

      if (!href) {
        return;
      }

      event.preventDefault();
      event.stopPropagation();
      setPending({ kind: "href", href });
    }

    function handlePopState() {
      if (bypassRef.current) {
        return;
      }

      pushGuardEntry();
      setPending({ kind: "back" });
    }

    window.addEventListener("beforeunload", handleBeforeUnload);
    document.addEventListener("click", handleClick, true);

    if (guardsBack) {
      window.addEventListener("popstate", handlePopState);
    }

    return () => {
      window.removeEventListener("beforeunload", handleBeforeUnload);
      document.removeEventListener("click", handleClick, true);
      window.removeEventListener("popstate", handlePopState);
      removalTimerRef.current = window.setTimeout(() => {
        if (!bypassRef.current && isOnGuardEntry()) {
          window.history.back();
        }
      });
    };
  }, [when]);

  const navigateAway = useCallback(
    (href: string) => {
      if (isOnGuardEntry()) {
        router.replace(href);
        return;
      }

      router.push(href);
    },
    [router],
  );

  const allowNavigation = useCallback(
    (href: string) => {
      bypassRef.current = true;
      navigateAway(href);
    },
    [navigateAway],
  );

  const leave = useCallback(
    (navigation: PendingNavigation) => {
      bypassRef.current = true;

      if (navigation.kind === "back") {
        window.history.go(isOnGuardEntry() ? -2 : -1);
        return;
      }

      navigateAway(navigation.href);
    },
    [navigateAway],
  );

  const requestNavigation = useCallback(
    (href: string) => {
      if (!when || bypassRef.current) {
        navigateAway(href);
        return;
      }

      setPending({ kind: "href", href });
    },
    [navigateAway, when],
  );

  const guardDialog = (
    <ConfirmDialog
      open={pending !== null}
      onOpenChange={(open) => {
        if (!open) {
          setPending(null);
        }
      }}
      title="Sair sem salvar?"
      consequence={message}
      tone="danger"
      cancelLabel="Continuar editando"
      confirmLabel="Descartar alterações"
      onConfirm={() => {
        if (pending) {
          leave(pending);
        }
      }}
    />
  );

  return { guardDialog, requestNavigation, allowNavigation };
}
