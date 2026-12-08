import type { ReactNode } from "react";

import { Icon } from "@/shared/components/icon";
import { cn } from "@/shared/lib/cn";

type FormAlertProps = Readonly<{
  message: string | null | undefined;
  action?: ReactNode;
  className?: string;
}>;

export function FormAlert({ message, action, className }: FormAlertProps) {
  if (!message) {
    return null;
  }

  return (
    <div
      role="alert"
      className={cn(
        "bg-danger-100 text-small text-danger-700 flex items-start gap-3 rounded-xl p-4 md:rounded-2xl",
        className,
      )}
    >
      <Icon name="psif-alerta" size="md" />
      <div className="flex min-w-0 flex-1 flex-col items-start gap-3">
        <p>{message}</p>
        {action}
      </div>
    </div>
  );
}
