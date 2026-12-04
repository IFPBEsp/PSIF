import { Icon } from "@/shared/components/icon";
import { cn } from "@/shared/lib/cn";

type FormAlertProps = Readonly<{
  message: string | null | undefined;
  className?: string;
}>;

export function FormAlert({ message, className }: FormAlertProps) {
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
      <p className="min-w-0">{message}</p>
    </div>
  );
}
