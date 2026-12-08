import * as React from "react";

import {
  fieldDisabledClassName,
  fieldInvalidClassName,
  fieldSurfaceClassName,
  fieldTextClassName,
} from "@/shared/components/ui/field-styles";
import { cn } from "@/shared/lib/cn";

function Input({ className, type, ...props }: React.ComponentProps<"input">) {
  return (
    <input
      type={type}
      data-slot="input"
      className={cn(
        fieldSurfaceClassName,
        fieldTextClassName,
        "min-h-(--control-min) w-full min-w-0",
        "placeholder:text-small placeholder:text-ink-700 placeholder:font-normal",
        "selection:bg-sky-300 selection:text-ink-900",
        fieldDisabledClassName,
        fieldInvalidClassName,
        className,
      )}
      {...props}
    />
  );
}

export { Input };
