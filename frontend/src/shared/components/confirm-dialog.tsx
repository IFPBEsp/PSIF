"use client";

import { useRef, useState } from "react";

import { ActionErrorAlert } from "@/shared/components/form/action-error-alert";
import { FormAlert } from "@/shared/components/form/form-alert";
import { ResponsiveDialog } from "@/shared/components/responsive-dialog";
import { Button } from "@/shared/components/ui/button";
import { useSessionStateRefresh } from "@/shared/hooks/use-session-state-refresh";
import type { ActionResult } from "@/shared/lib/api/action-result";
import {
  failureFromApiError,
  failureFromException,
  isFailedActionResult,
  type SubmitFailure,
} from "@/shared/lib/forms/submit-failure";

type ConfirmOutcome = void | boolean | ActionResult<unknown>;

type ConfirmDialogProps = Readonly<{
  open: boolean;
  onOpenChange: (open: boolean) => void;
  title: string;
  consequence: string;
  confirmLabel: string;
  pendingLabel?: string;
  cancelLabel?: string;
  tone?: "default" | "danger";
  error?: string | null;
  onConfirm: () => ConfirmOutcome | Promise<ConfirmOutcome>;
}>;

export function ConfirmDialog({
  open,
  onOpenChange,
  title,
  consequence,
  confirmLabel,
  pendingLabel,
  cancelLabel = "Cancelar",
  tone = "default",
  error,
  onConfirm,
}: ConfirmDialogProps) {
  const cancelRef = useRef<HTMLButtonElement>(null);
  const [pending, setPending] = useState(false);
  const [failure, setFailure] = useState<SubmitFailure | null>(null);
  const refreshSessionState = useSessionStateRefresh();
  const [wasOpen, setWasOpen] = useState(open);
  const isDanger = tone === "danger";

  if (open !== wasOpen) {
    setWasOpen(open);

    if (open) {
      setFailure(null);
    }
  }

  async function handleConfirm() {
    setPending(true);
    setFailure(null);

    try {
      const outcome = await onConfirm();

      if (isFailedActionResult(outcome)) {
        setFailure(failureFromApiError(outcome.error));
        refreshSessionState(outcome.error);
        return;
      }

      if (outcome !== false) {
        onOpenChange(false);
      }
    } catch (caught) {
      setFailure(failureFromException(caught, navigator.onLine));
      refreshSessionState(caught);
    } finally {
      setPending(false);
    }
  }

  const cancelButton = (
    <Button
      ref={cancelRef}
      type="button"
      variant={isDanger ? "default" : "outline"}
      size="screen"
      disabled={pending}
      onClick={() => onOpenChange(false)}
      className="md:w-full"
    >
      {cancelLabel}
    </Button>
  );

  const confirmButton = (
    <Button
      type="button"
      variant={isDanger ? "danger" : "default"}
      size="screen"
      disabled={pending}
      onClick={handleConfirm}
      className="md:w-full"
    >
      {pending ? (pendingLabel ?? `${confirmLabel}…`) : confirmLabel}
    </Button>
  );

  return (
    <ResponsiveDialog
      open={open}
      onOpenChange={(next) => {
        if (!pending) {
          onOpenChange(next);
        }
      }}
      title={title}
      description={consequence}
      role={isDanger ? "alertdialog" : "dialog"}
      onOpenAutoFocus={
        isDanger
          ? (event) => {
              event.preventDefault();
              cancelRef.current?.focus();
            }
          : undefined
      }
      footer={
        isDanger ? (
          <>
            {cancelButton}
            {confirmButton}
          </>
        ) : (
          <>
            {confirmButton}
            {cancelButton}
          </>
        )
      }
    >
      {failure && !error ? (
        <ActionErrorAlert
          message={failure.message}
          onRetry={failure.retryable ? handleConfirm : undefined}
          pending={pending}
        />
      ) : (
        <FormAlert message={error} />
      )}
    </ResponsiveDialog>
  );
}
