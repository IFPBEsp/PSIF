import { cva } from "class-variance-authority";

import { Badge } from "@/shared/components/ui/badge";
import { cn } from "@/shared/lib/cn";

export type StatusTone = "success" | "warning" | "danger" | "neutral" | "info";

const dotVariants = cva("size-2 shrink-0 rounded-full", {
  variants: {
    tone: {
      success: "bg-success-700",
      warning: "bg-warning-700",
      danger: "bg-danger-700",
      neutral: "bg-ink-700",
      info: "bg-primary",
    },
  },
});

const textVariants = cva("text-body", {
  variants: {
    tone: {
      success: "text-primary",
      warning: "text-warning-700",
      danger: "text-danger-700",
      neutral: "text-ink-700",
      info: "text-primary",
    },
  },
});

type StatusBadgeProps = Readonly<{
  tone: StatusTone;
  label: string;
  display?: "badge" | "text";
  className?: string;
}>;

export function StatusBadge({ tone, label, display = "badge", className }: StatusBadgeProps) {
  if (display === "text") {
    return <span className={cn(textVariants({ tone }), className)}>{label}</span>;
  }

  return (
    <Badge variant={tone} className={className}>
      <span aria-hidden="true" className={dotVariants({ tone })} />
      {label}
    </Badge>
  );
}

export const mutedRowClassName = "text-ink-700";
