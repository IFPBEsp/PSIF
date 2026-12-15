"use client";

import { useId, useRef, useState, type ChangeEvent } from "react";

import { DEFAULT_LIMIT_MESSAGE, FILE_RULES } from "@/features/files/constants/file-rules";
import {
  useDeleteStoredFile,
  useOwnerFiles,
  useUploadOwnerFile,
} from "@/features/files/hooks/use-owner-files";
import { fileContentPath, type FileOwnerRef } from "@/features/files/lib/file-owner";
import { formatFileSize } from "@/features/files/lib/format-file-size";
import { acceptAttribute, validateFile } from "@/features/files/lib/validate-file";
import type { StoredFileItem } from "@/features/files/types/file.types";
import { ConfirmDialog } from "@/shared/components/confirm-dialog";
import { EmptyState } from "@/shared/components/empty-state";
import { FormAlert } from "@/shared/components/form/form-alert";
import { Icon } from "@/shared/components/icon";
import { Button } from "@/shared/components/ui/button";
import { Skeleton } from "@/shared/components/ui/skeleton";
import { useSessionStateRefresh } from "@/shared/hooks/use-session-state-refresh";
import { failureFromException } from "@/shared/lib/forms/submit-failure";
import { formatDate } from "@/shared/utils/date";

const DEFAULT_REMOVE_CONSEQUENCE = "Ele deixará de aparecer para quem vê este registro.";
const LOAD_ERROR = "Não foi possível carregar os anexos. Tente novamente.";

type AttachmentListProps = Readonly<{
  owner: FileOwnerRef;
  canManage: boolean;
  limitMessage?: string;
  removeConsequence?: string;
}>;

export function AttachmentList({
  owner,
  canManage,
  limitMessage = DEFAULT_LIMIT_MESSAGE,
  removeConsequence = DEFAULT_REMOVE_CONSEQUENCE,
}: AttachmentListProps) {
  const inputRef = useRef<HTMLInputElement>(null);
  const hintId = useId();
  const [error, setError] = useState<string | null>(null);
  const [removing, setRemoving] = useState<StoredFileItem | null>(null);
  const files = useOwnerFiles(owner);
  const upload = useUploadOwnerFile(owner);
  const remove = useDeleteStoredFile(owner);
  const refreshSessionState = useSessionStateRefresh();
  const items = files.data ?? [];
  const atLimit = items.length >= FILE_RULES.ATTACHMENT.maxCount;

  async function handleChange(event: ChangeEvent<HTMLInputElement>) {
    const file = event.target.files?.[0];
    event.target.value = "";

    if (!file) {
      return;
    }

    const rejection = atLimit ? limitMessage : validateFile(file, "ATTACHMENT");
    if (rejection) {
      setError(rejection);
      return;
    }

    setError(null);

    try {
      await upload.mutateAsync(file);
    } catch (caught) {
      setError(failureFromException(caught, navigator.onLine).message);
      refreshSessionState(caught);
    }
  }

  const addButton = canManage ? (
    <div className="flex flex-col items-start gap-1">
      <Button
        type="button"
        variant="outline"
        disabled={upload.isPending || atLimit}
        aria-describedby={hintId}
        onClick={() => inputRef.current?.click()}
      >
        <Icon name="psif-mais" />
        {upload.isPending ? "Enviando anexo…" : "Adicionar anexo"}
      </Button>
      <p id={hintId} className="text-caption text-ink-700">
        {atLimit ? limitMessage : FILE_RULES.ATTACHMENT.hint}
      </p>
      <input
        ref={inputRef}
        type="file"
        accept={acceptAttribute("ATTACHMENT")}
        className="sr-only"
        tabIndex={-1}
        aria-hidden="true"
        onChange={handleChange}
      />
    </div>
  ) : null;

  if (files.isPending) {
    return (
      <div className="flex flex-col gap-2" aria-busy="true">
        <Skeleton className="h-(--target-min) w-full" />
        <Skeleton className="h-(--target-min) w-full" />
      </div>
    );
  }

  if (files.isError) {
    return <FormAlert message={LOAD_ERROR} />;
  }

  return (
    <div className="flex flex-col gap-3">
      {items.length === 0 ? (
        <EmptyState
          title="Nenhum anexo"
          description={canManage ? "Adicione um arquivo para quem vê este registro." : undefined}
          icon="psif-termo"
          action={addButton}
          headingLevel={2}
        />
      ) : (
        <>
          <ul className="bg-card flex flex-col gap-1 rounded-xl p-1 md:rounded-2xl">
            {items.map((item) => (
              <AttachmentRow
                key={item.id}
                item={item}
                canManage={canManage}
                onRemove={() => setRemoving(item)}
              />
            ))}
          </ul>
          {addButton}
        </>
      )}
      <FormAlert message={error} />
      <ConfirmDialog
        open={removing !== null}
        onOpenChange={(open) => {
          if (!open) {
            setRemoving(null);
          }
        }}
        title={removing ? `Remover o anexo "${removing.name}"?` : ""}
        consequence={removeConsequence}
        confirmLabel="Remover anexo"
        pendingLabel="Removendo anexo…"
        tone="danger"
        onConfirm={async () => {
          if (removing) {
            await remove.mutateAsync(removing.id);
          }
        }}
      />
    </div>
  );
}

type AttachmentRowProps = Readonly<{
  item: StoredFileItem;
  canManage: boolean;
  onRemove: () => void;
}>;

function AttachmentRow({ item, canManage, onRemove }: AttachmentRowProps) {
  return (
    <li className="hover:bg-ink-100 flex items-center gap-3 rounded-md p-(--list-row-pad)">
      <span className="text-primary flex size-(--tile-icon) shrink-0 items-center justify-center rounded-md bg-sky-100">
        <Icon name="psif-termo" />
      </span>
      <a
        href={fileContentPath(item.id)}
        target="_blank"
        rel="noopener noreferrer"
        className="flex min-w-0 flex-1 flex-col"
      >
        <span className="text-body text-primary truncate font-medium">{item.name}</span>
        <span className="text-caption text-ink-700">
          {formatFileSize(item.sizeBytes)} · {formatDate(item.uploadedAt)}
        </span>
      </a>
      {canManage ? (
        <Button
          type="button"
          variant="danger"
          size="sm"
          aria-label={`Remover o anexo ${item.name}`}
          onClick={onRemove}
        >
          Remover
        </Button>
      ) : null}
    </li>
  );
}
