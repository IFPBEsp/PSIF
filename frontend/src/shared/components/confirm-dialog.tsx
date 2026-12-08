"use client";

import { useRef, useState } from "react";

import { FormAlert } from "@/shared/components/form/form-alert";
import { ResponsiveDialog } from "@/shared/components/responsive-dialog";
import { Button } from "@/shared/components/ui/button";
import { OFFLINE_MESSAGE, UNEXPECTED_MESSAGE } from "@/shared/lib/forms/submit-error-message";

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
  onConfirm: () => void | boolean | Promise<void | boolean>;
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
  const [failure, setFailure] = useState<string | null>(null);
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
      const confirmed = await onConfirm();

      if (confirmed !== false) {
        onOpenChange(false);
      }
    } catch {
      setFailure(navigator.onLine ? UNEXPECTED_MESSAGE : OFFLINE_MESSAGE);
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
      <FormAlert message={error || failure} />
    </ResponsiveDialog>
  );
}
