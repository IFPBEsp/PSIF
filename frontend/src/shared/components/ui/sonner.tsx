"use client";

import { useTheme } from "next-themes";
import { Toaster as Sonner, type ToasterProps } from "sonner";

import { Icon } from "@/shared/components/icon";

export const TOAST_DURATION_MS = 4000;

const toastClassNames: NonNullable<ToasterProps["toastOptions"]>["classNames"] = {
  toast:
    "bg-popover text-popover-foreground shadow-flutuante text-small flex w-full items-start gap-3 rounded-xl p-4 md:rounded-2xl",
  icon: "mt-0.5 shrink-0",
  content: "flex min-w-0 flex-1 flex-col gap-1",
  title: "font-semibold",
  description: "text-ink-700",
  closeButton:
    "text-ink-700 hover:bg-ink-100 inline-flex min-h-(--target-min) min-w-(--target-min) items-center justify-center rounded-md",
};

export function Toaster(props: ToasterProps) {
  const { resolvedTheme } = useTheme();

  return (
    <Sonner
      theme={resolvedTheme === "dark" ? "dark" : "light"}
      position="top-center"
      duration={TOAST_DURATION_MS}
      className="z-(--z-toast)"
      icons={{
        success: <Icon name="psif-sucesso" size="md" className="text-success-700" />,
        error: <Icon name="psif-alerta" size="md" className="text-danger-700" />,
        warning: <Icon name="psif-alerta" size="md" className="text-warning-700" />,
      }}
      toastOptions={{ unstyled: true, classNames: toastClassNames }}
      {...props}
    />
  );
}
