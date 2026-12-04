"use client";

import { useEffect, useState } from "react";
import type { FieldPath, FieldValues, UseFormReturn } from "react-hook-form";

import type { ActionResult } from "@/shared/lib/api/action-result";
import { applyApiError } from "@/shared/lib/forms/apply-api-error";
import {
  OFFLINE_MESSAGE,
  UNEXPECTED_MESSAGE,
  describeSubmitError,
} from "@/shared/lib/forms/submit-error-message";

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
  const [formError, setFormError] = useState<string | null>(null);
  const [succeeded, setSucceeded] = useState(false);

  useEffect(() => {
    if (!succeeded) {
      return;
    }

    const subscription = form.watch(() => setSucceeded(false));

    return () => subscription.unsubscribe();
  }, [form, succeeded]);

  const onSubmit = form.handleSubmit(async (values) => {
    setFormError(null);

    let result: ActionResult<TResult>;

    try {
      result = await action(values);
    } catch {
      setFormError(navigator.onLine ? UNEXPECTED_MESSAGE : OFFLINE_MESSAGE);
      return;
    }

    if (!result.ok) {
      const fields = Object.keys(form.getValues()) as FieldPath<TFieldValues>[];
      const message = applyApiError(result.error, form.setError, { fields, fieldMap });
      setFormError(
        message === null ? null : describeSubmitError({ ...result.error, detail: message }),
      );
      return;
    }

    setSucceeded(true);
    onSuccess(result.data, values);
  });

  return { onSubmit, formError, succeeded, clearFormError: () => setFormError(null) };
}
