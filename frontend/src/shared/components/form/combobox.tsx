"use client";

import { useId, useState } from "react";

import { Icon } from "@/shared/components/icon";
import {
  Command,
  CommandEmpty,
  CommandGroup,
  CommandInput,
  CommandItem,
  CommandList,
} from "@/shared/components/ui/command";
import {
  Drawer,
  DrawerContent,
  DrawerDescription,
  DrawerHeader,
  DrawerTitle,
} from "@/shared/components/ui/drawer";
import { Popover, PopoverContent, PopoverTrigger } from "@/shared/components/ui/popover";
import { useIsMobile } from "@/shared/hooks/use-mobile";
import { useReturnFocus } from "@/shared/hooks/use-return-focus";
import { cn } from "@/shared/lib/cn";
import { includesText, normalizeText } from "@/shared/utils/text";

export type ComboboxOption = Readonly<{
  value: string;
  label: string;
}>;

type ComboboxProps = Readonly<{
  id?: string;
  label: string;
  options: readonly ComboboxOption[];
  value: string | null;
  onChange: (value: string | null) => void;
  placeholder?: string;
  searchPlaceholder?: string;
  emptyMessage?: string;
  allowCustomValue?: boolean;
  suggestionsHeading?: string;
  disabled?: boolean;
  className?: string;
  "aria-invalid"?: boolean;
  "aria-describedby"?: string;
}>;

export function Combobox({
  id,
  label,
  options,
  value,
  onChange,
  placeholder = "Selecione",
  searchPlaceholder = "Pesquisar",
  emptyMessage = "Nenhuma opção encontrada.",
  allowCustomValue = false,
  suggestionsHeading = "Já usados",
  disabled,
  className,
  "aria-invalid": ariaInvalid,
  "aria-describedby": ariaDescribedBy,
}: ComboboxProps) {
  const isMobile = useIsMobile();
  const { rememberFocus, restoreFocus } = useReturnFocus();
  const valueId = useId();
  const listId = useId();
  const [open, setOpen] = useState(false);
  const [query, setQuery] = useState("");

  const selected = options.find((option) => option.value === value);
  const displayValue = selected?.label ?? value;
  const trimmedQuery = query.trim();
  const hasExactMatch = options.some(
    (option) => normalizeText(option.label) === normalizeText(trimmedQuery),
  );
  const showCustom = allowCustomValue && trimmedQuery.length > 0 && !hasExactMatch;

  function changeOpen(next: boolean) {
    setOpen(next);

    if (!next) {
      setQuery("");
    }
  }

  function choose(next: string | null) {
    onChange(next);
    changeOpen(false);
  }

  const trigger = (
    <button
      id={id}
      type="button"
      role="combobox"
      aria-controls={listId}
      disabled={disabled}
      aria-haspopup={isMobile ? "dialog" : "listbox"}
      aria-expanded={open}
      aria-invalid={ariaInvalid}
      aria-describedby={ariaDescribedBy}
      aria-label={`${label}, ${displayValue ?? placeholder}`}
      onClick={isMobile ? () => changeOpen(true) : undefined}
      className={cn(
        "border-input bg-card text-h3 text-primary flex min-h-(--control-min) w-full items-center justify-between gap-2 rounded-lg border px-4 py-3 text-left font-medium",
        "outline-none transition-[background-color,border-color,box-shadow] duration-(--dur-fast) focus-within:border-primary focus-within:ring-1 focus-within:ring-inset focus-within:ring-primary aria-invalid:focus-within:ring-destructive",
        "aria-invalid:border-destructive disabled:cursor-not-allowed disabled:opacity-(--o-disabled)",
        className,
      )}
    >
      <span
        id={valueId}
        className={cn("min-w-0 truncate", !displayValue && "text-small text-ink-700 font-normal")}
      >
        {displayValue ?? placeholder}
      </span>
      <Icon name="psif-abrir-lista" size="md" className="text-ink-600" />
    </button>
  );

  const list = (
    <Command
      filter={(itemValue, search, keywords) =>
        includesText(keywords?.length ? keywords.join(" ") : itemValue, search) ? 1 : 0
      }
    >
      <CommandInput
        placeholder={searchPlaceholder}
        aria-label={searchPlaceholder}
        value={query}
        onValueChange={setQuery}
      />
      <CommandList id={listId}>
        <CommandEmpty>{showCustom ? null : emptyMessage}</CommandEmpty>
        {showCustom ? (
          <CommandGroup forceMount>
            <CommandItem
              forceMount
              value={`__custom__${trimmedQuery}`}
              onSelect={() => choose(trimmedQuery)}
            >
              <Icon name="psif-mais" size="sm" />
              <span>
                Usar “<span className="font-semibold">{trimmedQuery}</span>”
              </span>
            </CommandItem>
          </CommandGroup>
        ) : null}
        <CommandGroup heading={allowCustomValue ? suggestionsHeading : undefined}>
          {options.map((option) => (
            <CommandItem
              key={option.value}
              value={option.value}
              keywords={[option.label]}
              onSelect={() => choose(option.value)}
              data-checked={option.value === value}
              className="data-[checked=true]:text-primary data-[checked=true]:font-semibold"
            >
              <span className="min-w-0 flex-1">{option.label}</span>
              {option.value === value ? <Icon name="psif-sucesso" size="sm" /> : null}
            </CommandItem>
          ))}
        </CommandGroup>
      </CommandList>
    </Command>
  );

  if (isMobile) {
    return (
      <>
        {trigger}
        <Drawer open={open} onOpenChange={changeOpen}>
          <DrawerContent onOpenAutoFocus={rememberFocus} onCloseAutoFocus={restoreFocus}>
            <DrawerHeader>
              <DrawerTitle>{label}</DrawerTitle>
              <DrawerDescription className="sr-only">{searchPlaceholder}</DrawerDescription>
            </DrawerHeader>
            <div className="px-2 pb-[max(var(--sp-4),env(safe-area-inset-bottom))]">{list}</div>
          </DrawerContent>
        </Drawer>
      </>
    );
  }

  return (
    <Popover open={open} onOpenChange={changeOpen}>
      <PopoverTrigger asChild>{trigger}</PopoverTrigger>
      <PopoverContent align="start" className="w-(--radix-popover-trigger-width) min-w-64 p-1">
        {list}
      </PopoverContent>
    </Popover>
  );
}
