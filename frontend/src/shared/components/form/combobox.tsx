"use client";

import { useId, useState, type Ref } from "react";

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
import {
  fieldDisabledClassName,
  fieldInvalidClassName,
  fieldSurfaceClassName,
  fieldTextClassName,
} from "@/shared/components/ui/field-styles";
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
  onBlur?: () => void;
  ref?: Ref<HTMLButtonElement>;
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
  onBlur,
  ref,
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
      ref={ref}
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
      onBlur={onBlur}
      className={cn(
        fieldSurfaceClassName,
        fieldTextClassName,
        fieldDisabledClassName,
        fieldInvalidClassName,
        "flex min-h-(--control-min) w-full items-center justify-between gap-2 text-left",
        className,
      )}
    >
      <span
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
        <Drawer open={open} onOpenChange={changeOpen} autoFocus>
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
