"use client";

import { useState, type ComponentProps } from "react";

import { Icon } from "@/shared/components/icon";
import { Button } from "@/shared/components/ui/button";
import {
  fieldGroupInvalidClassName,
  fieldSurfaceClassName,
} from "@/shared/components/ui/field-styles";
import { Input } from "@/shared/components/ui/input";
import { cn } from "@/shared/lib/cn";
import { generateTemporaryPassword } from "@/shared/utils/temporary-password";

type TemporaryPasswordFieldProps = Omit<
  ComponentProps<typeof Input>,
  "value" | "onChange" | "type"
> & {
  value: string;
  onChange: (value: string) => void;
};

export function TemporaryPasswordField({
  value,
  onChange,
  className,
  ...inputProps
}: TemporaryPasswordFieldProps) {
  const [visible, setVisible] = useState(false);

  function generate() {
    onChange(generateTemporaryPassword());
    setVisible(true);
  }

  return (
    <div className="flex flex-col gap-2 md:flex-row md:items-start">
      <div
        className={cn(
          fieldSurfaceClassName,
          fieldGroupInvalidClassName,
          "relative flex min-h-(--control-min) min-w-0 flex-1",
        )}
      >
        <Icon
          name="psif-cadeado"
          size="md"
          className="text-ink-600 pointer-events-none absolute top-1/2 left-4 -translate-y-1/2"
        />
        <Input
          {...inputProps}
          type={visible ? "text" : "password"}
          autoComplete="new-password"
          spellCheck={false}
          value={value}
          onChange={(event) => onChange(event.target.value)}
          className={cn(
            "min-h-0 self-stretch border-0 bg-transparent pr-12 pl-12 focus-within:ring-0",
            className,
          )}
        />
        <Button
          type="button"
          variant="ghost"
          size="icon"
          aria-label="Mostrar senha"
          aria-pressed={visible}
          onClick={() => setVisible((current) => !current)}
          className="text-ink-700 aria-pressed:text-primary absolute top-1/2 right-1 -translate-y-1/2"
        >
          <Icon name="psif-mostrar-senha" size="md" />
        </Button>
      </div>
      <Button
        type="button"
        variant="outline"
        onClick={generate}
        className="md:min-h-(--control-min)"
      >
        Gerar senha
      </Button>
    </div>
  );
}
