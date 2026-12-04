import type { ReactNode } from "react";

import { EmptyState } from "@/shared/components/empty-state";
import { Button } from "@/shared/components/ui/button";

type ListEmptyStateProps = Readonly<{
  filtered: boolean;
  emptyTitle: string;
  filteredTitle: string;
  description?: string;
  action?: ReactNode;
  onClearFilters?: () => void;
  className?: string;
}>;

export function ListEmptyState({
  filtered,
  emptyTitle,
  filteredTitle,
  description,
  action,
  onClearFilters,
  className,
}: ListEmptyStateProps) {
  if (filtered) {
    return (
      <EmptyState
        icon="psif-busca"
        title={filteredTitle}
        description={description}
        className={className}
        action={
          onClearFilters ? (
            <Button type="button" variant="outline" onClick={onClearFilters}>
              Limpar filtros
            </Button>
          ) : null
        }
      />
    );
  }

  return (
    <EmptyState
      title={emptyTitle}
      description={description}
      action={action}
      className={className}
    />
  );
}
