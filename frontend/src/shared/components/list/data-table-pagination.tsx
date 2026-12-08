"use client";

import { Icon } from "@/shared/components/icon";
import { Button } from "@/shared/components/ui/button";
import { describePageRange } from "@/shared/lib/list/page-range";
import type { PageResponse } from "@/shared/types/page-response";

type DataTablePaginationProps = Readonly<{
  page: Pick<PageResponse<unknown>, "page" | "size" | "totalElements" | "totalPages">;
  onPageChange: (page: number) => void;
  disabled?: boolean;
}>;

export function DataTablePagination({ page, onPageChange, disabled }: DataTablePaginationProps) {
  const hasPrevious = page.page > 0;
  const hasNext = page.page + 1 < page.totalPages;

  return (
    <nav
      aria-label="Paginação"
      className="flex flex-col gap-2 px-4 py-3 md:flex-row md:items-center md:justify-between"
    >
      <p className="text-caption text-ink-700" aria-live="polite">
        {describePageRange(page)}
      </p>
      {page.totalPages > 1 ? (
        <div className="flex items-center gap-2">
          <Button
            type="button"
            variant="outline"
            size="sm"
            disabled={!hasPrevious || disabled}
            onClick={() => onPageChange(page.page - 1)}
          >
            <Icon name="psif-anterior" size="sm" />
            Anterior
          </Button>
          <span className="text-caption text-ink-700 px-1 tabular-nums">
            Página {page.page + 1} de {page.totalPages}
          </span>
          <Button
            type="button"
            variant="outline"
            size="sm"
            disabled={!hasNext || disabled}
            onClick={() => onPageChange(page.page + 1)}
          >
            Próxima
            <Icon name="psif-avancar" size="sm" />
          </Button>
        </div>
      ) : null}
    </nav>
  );
}
