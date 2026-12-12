"use client";

import { useEffect, useId, useRef, useState, type ChangeEvent } from "react";

import { FILE_RULES } from "@/features/files/constants/file-rules";
import { useOwnerFiles, useUploadOwnerFile } from "@/features/files/hooks/use-owner-files";
import { fileContentPath, type FileOwnerRef } from "@/features/files/lib/file-owner";
import { acceptAttribute, validateFile } from "@/features/files/lib/validate-file";
import { Avatar } from "@/shared/components/avatar";
import { FormAlert } from "@/shared/components/form/form-alert";
import { Button } from "@/shared/components/ui/button";
import { useSessionStateRefresh } from "@/shared/hooks/use-session-state-refresh";
import { failureFromException } from "@/shared/lib/forms/submit-failure";

type PhotoUploadProps = Readonly<{
  owner: FileOwnerRef;
  name: string;
  canManage: boolean;
}>;

export function PhotoUpload({ owner, name, canManage }: PhotoUploadProps) {
  const inputRef = useRef<HTMLInputElement>(null);
  const hintId = useId();
  const [previewUrl, setPreviewUrl] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const files = useOwnerFiles(owner);
  const upload = useUploadOwnerFile(owner);
  const refreshSessionState = useSessionStateRefresh();
  const current = files.data?.[0];
  const photoUrl = previewUrl ?? (current ? fileContentPath(current.id) : null);

  useEffect(() => {
    return () => {
      if (previewUrl) {
        URL.revokeObjectURL(previewUrl);
      }
    };
  }, [previewUrl]);

  async function handleChange(event: ChangeEvent<HTMLInputElement>) {
    const file = event.target.files?.[0];
    event.target.value = "";

    if (!file) {
      return;
    }

    const rejection = validateFile(file, "PHOTO");
    if (rejection) {
      setError(rejection);
      return;
    }

    setError(null);
    setPreviewUrl(URL.createObjectURL(file));

    try {
      await upload.mutateAsync(file);
    } catch (caught) {
      setError(failureFromException(caught, navigator.onLine).message);
      refreshSessionState(caught);
    } finally {
      setPreviewUrl(null);
    }
  }

  return (
    <div className="flex flex-col gap-3">
      <div className="flex items-center gap-4">
        <Avatar name={name} photoUrl={photoUrl} size="lg" />
        {canManage ? (
          <div className="flex flex-col items-start gap-1">
            <Button
              type="button"
              variant="outline"
              disabled={upload.isPending}
              aria-describedby={hintId}
              onClick={() => inputRef.current?.click()}
            >
              {upload.isPending ? "Enviando foto…" : current ? "Trocar foto" : "Escolher foto"}
            </Button>
            <p id={hintId} className="text-caption text-ink-700">
              {FILE_RULES.PHOTO.hint}
            </p>
            <input
              ref={inputRef}
              type="file"
              accept={acceptAttribute("PHOTO")}
              className="sr-only"
              tabIndex={-1}
              aria-hidden="true"
              onChange={handleChange}
            />
          </div>
        ) : null}
      </div>
      <FormAlert message={error} />
    </div>
  );
}
