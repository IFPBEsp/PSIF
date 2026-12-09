"use client";

import { FormAlert } from "@/shared/components/form/form-alert";
import { Button } from "@/shared/components/ui/button";
import { RETRY_LABEL } from "@/shared/lib/system-states";

type ActionErrorAlertProps = Readonly<{
  message: string | null | undefined;
  onRetry?: () => void;
  pending?: boolean;
  className?: string;
}>;

export function ActionErrorAlert({ message, onRetry, pending, className }: ActionErrorAlertProps) {
  return (
    <FormAlert
      message={message}
      className={className}
      action={
        onRetry ? (
          <Button type="button" variant="outline" size="sm" disabled={pending} onClick={onRetry}>
            {RETRY_LABEL}
          </Button>
        ) : null
      }
    />
  );
}
