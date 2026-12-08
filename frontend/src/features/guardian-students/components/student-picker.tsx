"use client";

import { useState, useTransition } from "react";

import { selectStudentAction } from "@/features/guardian-students/api/select-student.action";
import type { GuardianStudent } from "@/features/guardian-students/types/guardian-student.types";
import { ActionErrorAlert } from "@/shared/components/form/action-error-alert";
import { Icon } from "@/shared/components/icon";
import { useSessionStateRefresh } from "@/shared/hooks/use-session-state-refresh";
import { cn } from "@/shared/lib/cn";
import {
  failureFromApiError,
  failureFromException,
  type SubmitFailure,
} from "@/shared/lib/forms/submit-failure";

type StudentPickerProps = Readonly<{
  students: readonly GuardianStudent[];
  selectedId: string | null;
}>;

const TITLE_ID = "escolha-do-aluno";

export function StudentPicker({ students, selectedId }: StudentPickerProps) {
  const [pending, startTransition] = useTransition();
  const [pendingId, setPendingId] = useState<string | null>(null);
  const [failure, setFailure] = useState<SubmitFailure | null>(null);
  const [lastStudentId, setLastStudentId] = useState<string | null>(null);
  const refreshSessionState = useSessionStateRefresh();

  const selectedName = students.find((student) => student.id === selectedId)?.name;

  function choose(studentId: string) {
    if (pending) {
      return;
    }

    setFailure(null);
    setLastStudentId(studentId);
    setPendingId(studentId);

    startTransition(async () => {
      try {
        const result = await selectStudentAction(studentId);
        if (!result.ok) {
          setFailure(failureFromApiError(result.error));
          refreshSessionState(result.error);
        }
      } catch (caught) {
        setFailure(failureFromException(caught, navigator.onLine));
        refreshSessionState(caught);
      } finally {
        setPendingId(null);
      }
    });
  }

  return (
    <section aria-labelledby={TITLE_ID} className="flex flex-col gap-4">
      <div className="flex flex-col gap-2">
        <h1 id={TITLE_ID} className="text-display text-primary font-semibold">
          Escolha o aluno
        </h1>
        <p className="text-body text-ink-700">
          Agenda, perfil e pedidos mostram as informações do aluno escolhido.
        </p>
      </div>
      <ActionErrorAlert
        message={failure?.message}
        onRetry={failure?.retryable && lastStudentId ? () => choose(lastStudentId) : undefined}
        pending={pending}
      />
      <ul className="grid gap-3 sm:grid-cols-2">
        {students.map((student) => {
          const current = student.id === selectedId;

          return (
            <li key={student.id}>
              <button
                type="button"
                aria-pressed={current}
                aria-busy={pendingId === student.id}
                aria-disabled={pending}
                onClick={() => choose(student.id)}
                className={cn(
                  "bg-card flex min-h-(--control-min) w-full items-center gap-3 rounded-xl p-4 text-left transition-colors duration-(--dur-fast) md:rounded-2xl",
                  "mouse:hover:bg-ink-100 focus-visible:ring-ring focus-visible:ring-2 focus-visible:outline-none active:bg-ink-100",
                  "aria-disabled:cursor-not-allowed aria-disabled:opacity-(--o-disabled)",
                  current && "ring-primary ring-2",
                )}
              >
                <span className="flex min-w-0 flex-1 flex-col gap-1">
                  <span className="text-body text-primary font-semibold">{student.name}</span>
                  <span className="text-small text-ink-700">
                    {student.className ?? "Sem turma no momento"}
                  </span>
                </span>
                {current ? (
                  <span className="text-caption text-primary flex shrink-0 items-center gap-1 font-semibold">
                    <Icon name="psif-sucesso" size="sm" />
                    Escolhido
                  </span>
                ) : null}
              </button>
            </li>
          );
        })}
      </ul>
      <p role="status" className="sr-only">
        {selectedName ? `Aluno escolhido: ${selectedName}` : ""}
      </p>
    </section>
  );
}
