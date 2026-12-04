import * as React from "react";

import { cn } from "@/shared/lib/cn";

function Input({ className, type, ...props }: React.ComponentProps<"input">) {
  return (
    <input
      type={type}
      data-slot="input"
      className={cn(
        "border-input bg-card text-h3 text-primary min-h-(--control-min) w-full min-w-0 rounded-lg border px-4 py-3 font-medium outline-none transition-[background-color,border-color,box-shadow] duration-(--dur-fast)",
        "focus-within:border-primary focus-within:ring-primary focus-within:ring-1 focus-within:ring-inset",
        "placeholder:text-small placeholder:text-ink-700 placeholder:font-normal",
        "selection:bg-sky-300 selection:text-ink-900",
        "disabled:cursor-not-allowed disabled:opacity-(--o-disabled)",
        "aria-invalid:border-destructive aria-invalid:focus-within:ring-destructive",
        className,
      )}
      {...props}
    />
  );
}

export { Input };
