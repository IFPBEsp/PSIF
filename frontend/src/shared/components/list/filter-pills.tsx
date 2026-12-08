"use client";

import { ToggleGroup } from "radix-ui";

import { cn } from "@/shared/lib/cn";

export type FilterOption<TValue extends string> = Readonly<{
  value: TValue;
  label: string;
}>;

type FilterPillsProps<TValue extends string> = Readonly<{
  label: string;
  options: readonly FilterOption<TValue>[];
  value: TValue;
  onChange: (value: TValue) => void;
  className?: string;
}>;

export function FilterPills<TValue extends string>({
  label,
  options,
  value,
  onChange,
  className,
}: FilterPillsProps<TValue>) {
  return (
    <ToggleGroup.Root
      type="single"
      aria-label={label}
      value={value}
      onValueChange={(next) => {
        if (next) {
          onChange(next as TValue);
        }
      }}
      className={cn("flex gap-2 overflow-x-auto py-1.5", className)}
    >
      {options.map((option) => (
        <ToggleGroup.Item
          key={option.value}
          value={option.value}
          className="text-small text-primary data-[state=on]:bg-primary data-[state=on]:text-primary-foreground hover:bg-ink-100 data-[state=on]:hover:bg-navy-800 relative inline-flex min-h-(--target-fine) shrink-0 items-center rounded-full border border-(--line-on-sky) bg-transparent px-3 py-1 font-medium whitespace-nowrap transition-colors duration-(--dur-fast) data-[state=on]:border-transparent data-[state=on]:font-semibold before:absolute before:inset-x-0 before:-inset-y-1.5 before:content-['']"
        >
          {option.label}
        </ToggleGroup.Item>
      ))}
    </ToggleGroup.Root>
  );
}
