"use client";

import { Icon } from "@/shared/components/icon";
import { Button } from "@/shared/components/ui/button";
import { cn } from "@/shared/lib/cn";

export type ActiveFilter = Readonly<{
  id: string;
  label: string;
  onRemove: () => void;
}>;

type ActiveFiltersProps = Readonly<{
  filters: readonly ActiveFilter[];
  onClearAll: () => void;
  className?: string;
}>;

export function ActiveFilters({ filters, onClearAll, className }: ActiveFiltersProps) {
  if (filters.length === 0) {
    return null;
  }

  return (
    <div className={cn("flex flex-wrap items-center gap-2", className)}>
      <span className="text-caption text-ink-700 font-semibold">Filtros ativos:</span>
      <ul className="flex flex-wrap gap-2">
        {filters.map((filter) => (
          <li key={filter.id}>
            <button
              type="button"
              onClick={filter.onRemove}
              aria-label={`Remover filtro ${filter.label}`}
              className="text-small text-primary hover:bg-ink-100 inline-flex min-h-(--target-min) items-center gap-2 bg-card rounded-full py-2 pr-3 pl-4 font-medium transition-colors duration-(--dur-fast)"
            >
              {filter.label}
              <Icon name="psif-fechar" size="sm" />
            </button>
          </li>
        ))}
      </ul>
      <Button type="button" variant="link" onClick={onClearAll} className="px-2">
        Limpar filtros
      </Button>
    </div>
  );
}
