"use client";

import { useEffect, useId, useState, type KeyboardEvent } from "react";

import { Icon } from "@/shared/components/icon";
import { Button } from "@/shared/components/ui/button";
import { Input } from "@/shared/components/ui/input";
import { cn } from "@/shared/lib/cn";
import { MIN_SEARCH_LENGTH, normalizeSearchTerm } from "@/shared/utils/search-term";

export const SEARCH_DEBOUNCE_MS = 300;

type SearchInputProps = Readonly<{
  value: string | null;
  onSearch: (term: string | null) => void;
  label: string;
  placeholder?: string;
  className?: string;
}>;

export function SearchInput({ value, onSearch, label, placeholder, className }: SearchInputProps) {
  const hintId = useId();
  const [draft, setDraft] = useState(value ?? "");
  const [syncedValue, setSyncedValue] = useState(value);
  const [sentTerm, setSentTerm] = useState(value);

  if (value !== syncedValue) {
    setSyncedValue(value);

    if (value !== sentTerm) {
      setSentTerm(value);
      setDraft(value ?? "");
    }
  }

  useEffect(() => {
    const term = normalizeSearchTerm(draft);

    if (term === value || term === sentTerm) {
      return;
    }

    const timer = window.setTimeout(() => {
      setSentTerm(term);
      onSearch(term);
    }, SEARCH_DEBOUNCE_MS);

    return () => window.clearTimeout(timer);
  }, [draft, onSearch, sentTerm, value]);

  const showHint = draft.trim().length > 0 && draft.trim().length < MIN_SEARCH_LENGTH;

  function clear() {
    const hasActiveSearch = value !== null || sentTerm !== null;

    setDraft("");
    setSentTerm(null);

    if (hasActiveSearch) {
      onSearch(null);
    }
  }

  function handleKeyDown(event: KeyboardEvent<HTMLInputElement>) {
    if (event.key === "Escape" && draft.length > 0) {
      event.preventDefault();
      clear();
    }
  }

  return (
    <div role="search" className={cn("flex flex-col gap-1", className)}>
      <div className="bg-ink-100 focus-within:bg-card focus-within:ring-primary relative rounded-lg transition-[background-color,box-shadow] duration-(--dur-fast) focus-within:ring-2 focus-within:ring-inset">
        <Icon
          name="psif-busca"
          size="md"
          className="text-ink-600 pointer-events-none absolute top-1/2 left-4 -translate-y-1/2"
        />
        <Input
          type="search"
          aria-label={label}
          aria-describedby={showHint ? hintId : undefined}
          placeholder={placeholder ?? label}
          value={draft}
          onChange={(event) => setDraft(event.target.value)}
          onKeyDown={handleKeyDown}
          className="text-body min-h-(--target-min) border-0 bg-transparent py-2 pr-12 pl-12 font-normal focus-within:ring-0 [&::-webkit-search-cancel-button]:hidden"
        />
        {draft.length > 0 ? (
          <Button
            type="button"
            variant="ghost"
            size="icon"
            onClick={clear}
            aria-label="Limpar busca"
            className="text-ink-700 absolute top-1/2 right-0 -translate-y-1/2"
          >
            <Icon name="psif-fechar" size="sm" />
          </Button>
        ) : null}
      </div>
      {showHint ? (
        <p id={hintId} className="text-caption text-ink-700 px-1">
          Digite pelo menos {MIN_SEARCH_LENGTH} caracteres para pesquisar.
        </p>
      ) : null}
    </div>
  );
}
