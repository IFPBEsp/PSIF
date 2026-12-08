import * as React from "react";
import { cva, type VariantProps } from "class-variance-authority";
import { Slot } from "radix-ui";

import { cn } from "@/shared/lib/cn";

const buttonVariants = cva(
  "inline-flex shrink-0 items-center justify-center gap-2 rounded-lg font-semibold whitespace-nowrap transition-colors duration-(--dur-fast) disabled:pointer-events-none disabled:opacity-(--o-disabled) aria-disabled:pointer-events-none aria-disabled:opacity-(--o-disabled) [&_svg]:pointer-events-none [&_svg]:shrink-0 [&_svg:not([class*='size-'])]:size-(--ic-md)",
  {
    variants: {
      variant: {
        default:
          "bg-primary text-primary-foreground shadow-acao hover:bg-navy-800 active:bg-navy-900",
        outline: "border-primary bg-card text-primary border hover:bg-ink-100 active:bg-ink-100",
        ghost: "text-primary hover:bg-ink-100 active:bg-ink-100",
        danger: "text-destructive hover:bg-danger-100 active:bg-danger-100",
        link: "text-primary font-medium underline underline-offset-4",
        destructive: "bg-destructive text-primary-foreground hover:bg-destructive/90",
        secondary: "bg-secondary text-secondary-foreground hover:bg-ink-200",
      },
      size: {
        default: "text-small min-h-(--target-min) px-4",
        screen:
          "text-h2 md:text-small min-h-(--control-min) w-full px-4 md:min-h-(--target-min) md:w-auto",
        sm: "text-small mouse:min-h-(--target-fine) min-h-(--target-min) px-3",
        lg: "text-h2 min-h-(--control-min) px-6",
        icon: "mouse:size-(--target-fine) size-(--target-min) rounded-full",
        "icon-xs": "size-6 rounded-md [&_svg:not([class*='size-'])]:size-3",
        "icon-sm": "size-8",
        "icon-lg": "size-10",
      },
    },
    defaultVariants: {
      variant: "default",
      size: "default",
    },
  },
);

function Button({
  className,
  variant = "default",
  size = "default",
  asChild = false,
  ...props
}: React.ComponentProps<"button"> &
  VariantProps<typeof buttonVariants> & {
    asChild?: boolean;
  }) {
  const Comp = asChild ? Slot.Root : "button";

  return (
    <Comp
      data-slot="button"
      data-variant={variant}
      data-size={size}
      className={cn(buttonVariants({ variant, size, className }))}
      {...props}
    />
  );
}

export { Button, buttonVariants };
