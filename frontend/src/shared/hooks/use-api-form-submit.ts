"use client";

import { useEffect, useState } from "react";
import type { FieldPath, FieldValues, UseFormReturn } from "react-hook-form";

import { useSessionStateRefresh } from "@/shared/hooks/use-session-state-refresh";
import type { ActionResult } from "@/shared/lib/api/action-result";
import { applyApiError } from "@/shared/lib/forms/apply-api-error";
import {
  failureFromApiError,
  failureFromException,
  type SubmitFailure,
} from "@/shared/lib/forms/submit-failure";

type ApiFormSubmitOptions<
  TFieldValues extends FieldValues,
  TTransformedValues extends FieldValues,
  TResult,
> = {
  action: (values: TTransformedValues) => Promise<ActionResult<TResult>>;
  onSuccess: (data: TResult, values: TTransformedValues) => void;
  fieldMap?: Partial<Record<string, FieldPath<TFieldValues>>>;
};

export function useApiFormSubmit<
  TFieldValues extends FieldValues,
  TTransformedValues extends FieldValues,
  TResult,
>(
  form: UseFormReturn<TFieldValues, unknown, TTransformedValues>,
  { action, onSuccess, fieldMap }: ApiFormSubmitOptions<TFieldValues, TTransformedValues, TResult>,
) {
  const [failure, setFailure] = useState<SubmitFailure | null>(null);
  const [succeeded, setSucceeded] = useState(false);
  const refreshSessionState = useSessionStateRefresh();

  useEffect(() => {
    if (!succeeded) {
      return;
    }

    const subscription = form.watch(() => setSucceeded(false));

    return () => subscription.unsubscribe();
  }, [form, succeeded]);

  const onSubmit = form.handleSubmit(async (values) => {
    setFailure(null);

    let result: ActionResult<TResult>;

    try {
      result = await action(values);
    } catch (error) {
      setFailure(failureFromException(error, navigator.onLine));
      refreshSessionState(error);
      return;
    }

    if (!result.ok) {
      const message = applyApiError(result.error, form.setError, {
        values: form.getValues(),
        fieldMap,
      });

      setFailure(message === null ? null : failureFromApiError(result.error, message));
      refreshSessionState(result.error);
      return;
    }

    setSucceeded(true);
    onSuccess(result.data, values);
  });

  return {
    onSubmit,
    formError: failure?.message ?? null,
    retry: failure?.retryable ? onSubmit : undefined,
    succeeded,
    clearFormError: () => setFailure(null),
  };
}
