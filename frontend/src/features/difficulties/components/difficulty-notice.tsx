import { Icon } from "@/shared/components/icon";
import { Button } from "@/shared/components/ui/button";

type DifficultyNoticeProps = Readonly<{
  message: string | null;
  onDismiss?: () => void;
}>;

export function DifficultyNotice({ message, onDismiss }: DifficultyNoticeProps) {
  if (!message) {
    return null;
  }

  return (
    <div
      role="status"
      className="bg-success-100 text-small text-success-700 flex items-center justify-between gap-3 rounded-xl px-4 py-3 font-medium md:rounded-2xl"
    >
      <div className="flex min-w-0 items-center gap-2">
        <Icon name="psif-sucesso" size="md" />
        <p>{message}</p>
      </div>
      {onDismiss ? (
        <Button
          type="button"
          variant="ghost"
          size="sm"
          onClick={onDismiss}
          aria-label="Fechar aviso"
          className="text-success-700 shrink-0"
        >
          <Icon name="psif-fechar" size="sm" />
        </Button>
      ) : null}
    </div>
  );
}
