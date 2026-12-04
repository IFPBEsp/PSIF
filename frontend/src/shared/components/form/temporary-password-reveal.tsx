"use client";

import { useState } from "react";

import { ResponsiveDialog } from "@/shared/components/responsive-dialog";
import { Button } from "@/shared/components/ui/button";

type TemporaryPasswordRevealProps = Readonly<{
  password: string | null;
  recipientName: string;
  onClose: () => void;
}>;

export function TemporaryPasswordReveal({
  password,
  recipientName,
  onClose,
}: TemporaryPasswordRevealProps) {
  const [copyStatus, setCopyStatus] = useState<"idle" | "copied" | "failed">("idle");

  async function copy() {
    if (!password) {
      return;
    }

    try {
      await navigator.clipboard.writeText(password);
      setCopyStatus("copied");
    } catch {
      setCopyStatus("failed");
    }
  }

  function close() {
    setCopyStatus("idle");
    onClose();
  }

  return (
    <ResponsiveDialog
      open={password !== null}
      onOpenChange={(open) => {
        if (!open) {
          close();
        }
      }}
      dismissible={false}
      title="Senha provisória"
      description={`Repasse esta senha para ${recipientName}. Ela aparece só desta vez: depois de fechar, não é possível vê-la de novo.`}
      footer={
        <>
          <Button type="button" size="screen" onClick={close} className="md:w-full">
            Já repassei a senha
          </Button>
          <Button
            type="button"
            variant="outline"
            size="screen"
            onClick={copy}
            className="md:w-full"
          >
            Copiar senha
          </Button>
        </>
      }
    >
      <div className="flex flex-col gap-2">
        <p className="bg-ink-100 text-h1 text-primary rounded-lg px-4 py-3 text-center font-semibold tracking-wider break-all tabular-nums select-all">
          {password}
        </p>
        <p aria-live="polite" className="text-caption text-ink-700 min-h-5 text-center">
          {copyStatus === "copied" ? "Senha copiada." : null}
          {copyStatus === "failed" ? "Não foi possível copiar. Selecione a senha e copie." : null}
        </p>
      </div>
    </ResponsiveDialog>
  );
}
