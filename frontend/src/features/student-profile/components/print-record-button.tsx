"use client";

import { useState, useTransition } from "react";

import { registerRecordPrintAction } from "@/features/student-profile/api/register-record-print.action";
import { StudentRecordSheet } from "@/features/student-profile/components/student-record-sheet";
import {
  PRINT_RECORD_LABEL,
  PRINTING_RECORD_LABEL,
  STUDENT_RECORD_TITLE,
} from "@/features/student-profile/constants/student-profile-messages";
import type { StudentProfile } from "@/features/student-profile/types/student-profile.types";
import { requestRecordPrint } from "@/features/student-profile/lib/request-record-print";
import { ActionErrorAlert } from "@/shared/components/form/action-error-alert";
import { PrintDocument } from "@/shared/components/print/print-document";
import { Button } from "@/shared/components/ui/button";
import { useSessionStateRefresh } from "@/shared/hooks/use-session-state-refresh";
import {
  failureFromApiError,
  failureFromException,
  type SubmitFailure,
} from "@/shared/lib/forms/submit-failure";

type PrintRecordButtonProps = Readonly<{
  profile: StudentProfile;
}>;

export function PrintRecordButton({ profile }: PrintRecordButtonProps) {
  const [pending, startTransition] = useTransition();
  const [printedAt, setPrintedAt] = useState<string | null>(null);
  const [opening, setOpening] = useState(false);
  const [failure, setFailure] = useState<SubmitFailure | null>(null);
  const refreshSessionState = useSessionStateRefresh();
  const busy = pending || opening;

  function print() {
    if (busy) {
      return;
    }

    setFailure(null);
    startTransition(() =>
      requestRecordPrint(() => registerRecordPrintAction(profile.header.id), {
        onRegistered: (registeredAt) => {
          setPrintedAt(registeredAt);
          setOpening(true);
        },
        onRejected: (error) => {
          setFailure(failureFromApiError(error));
          refreshSessionState(error);
        },
        onException: (error) => {
          setFailure(failureFromException(error, navigator.onLine));
          refreshSessionState(error);
        },
      }),
    );
  }

  function handlePrintError(error: unknown) {
    setOpening(false);
    setPrintedAt(null);
    setFailure(failureFromException(error, navigator.onLine));
  }

  return (
    <div className="flex flex-col gap-3 md:items-end">
      <Button
        type="button"
        variant="outline"
        size="screen"
        aria-disabled={busy}
        aria-busy={busy}
        onClick={print}
      >
        {busy ? PRINTING_RECORD_LABEL : PRINT_RECORD_LABEL}
      </Button>
      <ActionErrorAlert
        message={failure?.message}
        onRetry={failure?.retryable ? print : undefined}
        pending={busy}
      />
      {printedAt ? (
        <PrintDocument
          key={printedAt}
          title={STUDENT_RECORD_TITLE}
          printedAt={printedAt}
          confidential
          onOpened={() => setOpening(false)}
          onError={handlePrintError}
          onDismiss={() => setPrintedAt(null)}
        >
          {(imagesReady) => <StudentRecordSheet profile={profile} showPhoto={imagesReady} />}
        </PrintDocument>
      ) : null}
    </div>
  );
}
