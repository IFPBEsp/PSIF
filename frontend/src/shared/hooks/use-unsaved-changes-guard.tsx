"use client";

import { useRouter } from "next/navigation";
import { useCallback, useEffect, useRef, useState } from "react";

import { ConfirmDialog } from "@/shared/components/confirm-dialog";
import { isGuardedNavigation } from "@/shared/lib/forms/guarded-navigation";

type PendingNavigation = { kind: "href"; href: string } | { kind: "back" };

const DEFAULT_MESSAGE = "Você tem alterações não salvas. Se sair agora, elas serão perdidas.";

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
  const guardEntryRef = useRef(false);

  useEffect(() => {
    if (!when) {
      if (guardEntryRef.current && !bypassRef.current) {
        guardEntryRef.current = false;
        window.history.back();
      }

      return;
    }

    bypassRef.current = false;

    if (!guardEntryRef.current) {
      window.history.pushState(window.history.state, "", window.location.href);
      guardEntryRef.current = true;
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

      window.history.pushState(window.history.state, "", window.location.href);
      setPending({ kind: "back" });
    }

    window.addEventListener("beforeunload", handleBeforeUnload);
    document.addEventListener("click", handleClick, true);
    window.addEventListener("popstate", handlePopState);

    return () => {
      window.removeEventListener("beforeunload", handleBeforeUnload);
      document.removeEventListener("click", handleClick, true);
      window.removeEventListener("popstate", handlePopState);
    };
  }, [when]);

  const navigateAway = useCallback(
    (href: string) => {
      if (guardEntryRef.current) {
        guardEntryRef.current = false;
        router.replace(href);
        return;
      }

      router.push(href);
    },
    [router],
  );

  const allowNavigation = useCallback(
    (href?: string) => {
      bypassRef.current = true;

      if (href) {
        navigateAway(href);
      }
    },
    [navigateAway],
  );

  const leave = useCallback(
    (navigation: PendingNavigation) => {
      bypassRef.current = true;

      if (navigation.kind === "back") {
        window.history.go(guardEntryRef.current ? -2 : -1);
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
