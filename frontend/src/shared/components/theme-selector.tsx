"use client";

import { useTheme } from "next-themes";
import { useId, useSyncExternalStore } from "react";

import { Button } from "@/shared/components/ui/button";

export const APPEARANCE_LABEL = "Aparência";

export const themeOptions = [
  { value: "light", label: "Claro" },
  { value: "dark", label: "Escuro" },
  { value: "system", label: "Sistema" },
] as const;

const subscribe = () => () => {};

function useMounted() {
  return useSyncExternalStore(
    subscribe,
    () => true,
    () => false,
  );
}

export function ThemeSelector() {
  const { theme, setTheme } = useTheme();
  const mounted = useMounted();
  const labelId = useId();

  return (
    <div role="group" aria-labelledby={labelId} className="flex flex-col gap-2">
      <span id={labelId} className="text-caption text-primary font-semibold">
        {APPEARANCE_LABEL}
      </span>
      <div className="flex flex-wrap gap-2">
        {themeOptions.map((option) => (
          <Button
            key={option.value}
            type="button"
            variant="ghost"
            aria-pressed={mounted && theme === option.value}
            onClick={() => setTheme(option.value)}
            className="text-small text-primary aria-pressed:bg-primary aria-pressed:text-primary-foreground aria-pressed:hover:bg-navy-800 min-h-(--target-min) rounded-full border border-(--line-on-sky) bg-transparent px-4 font-medium aria-pressed:font-semibold"
          >
            {option.label}
          </Button>
        ))}
      </div>
    </div>
  );
}
