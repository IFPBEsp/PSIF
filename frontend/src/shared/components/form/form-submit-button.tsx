"use client";

import { useFormState, type Control, type FieldValues } from "react-hook-form";

import { Button } from "@/shared/components/ui/button";

type FormSubmitButtonProps<TFieldValues extends FieldValues, TTransformedValues> = Readonly<{
  control: Control<TFieldValues, unknown, TTransformedValues>;
  label: string;
  succeeded: boolean;
  pendingLabel?: string;
  disabled?: boolean;
  className?: string;
}>;

export function FormSubmitButton<TFieldValues extends FieldValues, TTransformedValues>({
  control,
  label,
  succeeded,
  pendingLabel = "Salvando…",
  disabled = false,
  className,
}: FormSubmitButtonProps<TFieldValues, TTransformedValues>) {
  const { isSubmitting } = useFormState({ control });
  const blocked = isSubmitting || succeeded || disabled;

  return (
    <Button
      type="submit"
      size="screen"
      disabled={blocked}
      aria-disabled={blocked}
      className={className}
    >
      {isSubmitting ? pendingLabel : label}
    </Button>
  );
}
