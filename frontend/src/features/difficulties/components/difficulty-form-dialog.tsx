"use client";

import { useState } from "react";

import { DifficultyForm } from "@/features/difficulties/components/difficulty-form";
import {
  DIFFICULTY_UNSAVED_CHANGES_MESSAGE,
  NEW_DIFFICULTY_TITLE,
} from "@/features/difficulties/constants/difficulty-messages";
import type { Difficulty } from "@/features/difficulties/types/difficulty.types";
import { ConfirmDialog } from "@/shared/components/confirm-dialog";
import { ResponsiveDialog } from "@/shared/components/responsive-dialog";

type DifficultyFormDialogProps = Readonly<{
  open: boolean;
  onOpenChange: (open: boolean) => void;
  onCreated: (difficulty: Difficulty) => void;
}>;

/**
 * Abre o cadastro de dificuldade dentro de outra tela (por exemplo, T07 Cadastro de aluno)
 * e devolve a dificuldade criada sem sair do formulário atual (RN-05).
 */
export function DifficultyFormDialog({
  open,
  onOpenChange,
  onCreated,
}: DifficultyFormDialogProps) {
  const [dirty, setDirty] = useState(false);
  const [confirmDiscardOpen, setConfirmDiscardOpen] = useState(false);

  function closeNow() {
    setDirty(false);
    setConfirmDiscardOpen(false);
    onOpenChange(false);
  }

  function requestClose() {
    if (dirty) {
      setConfirmDiscardOpen(true);
      return;
    }

    closeNow();
  }

  function handleOpenChange(next: boolean) {
    if (!next) {
      requestClose();
      return;
    }

    onOpenChange(true);
  }

  return (
    <>
      <ResponsiveDialog
        open={open}
        onOpenChange={handleOpenChange}
        title={NEW_DIFFICULTY_TITLE}
        dismissible={!dirty}
      >
        {open ? (
          <DifficultyForm
            embedded
            onDirtyChange={setDirty}
            onCancel={requestClose}
            onSuccess={(difficulty) => {
              onCreated(difficulty);
              closeNow();
            }}
          />
        ) : null}
      </ResponsiveDialog>
      <ConfirmDialog
        open={confirmDiscardOpen}
        onOpenChange={setConfirmDiscardOpen}
        title="Sair sem salvar?"
        consequence={DIFFICULTY_UNSAVED_CHANGES_MESSAGE}
        tone="danger"
        cancelLabel="Continuar editando"
        confirmLabel="Descartar alterações"
        onConfirm={closeNow}
      />
    </>
  );
}
