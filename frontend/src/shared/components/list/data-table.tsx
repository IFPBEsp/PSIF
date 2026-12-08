"use client";

import { createColumnHelper, tableFeatures, useTable, type RowData } from "@tanstack/react-table";
import { useMemo, type ReactNode } from "react";

import { Icon } from "@/shared/components/icon";
import { DataTablePagination } from "@/shared/components/list/data-table-pagination";
import { mutedRowClassName } from "@/shared/components/status-badge";
import { Button } from "@/shared/components/ui/button";
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/shared/components/ui/table";
import { cn } from "@/shared/lib/cn";
import { toAriaSort, type SortState } from "@/shared/lib/list/sort";
import type { PageResponse } from "@/shared/types/page-response";

export type DataTableColumn<TData extends RowData> = Readonly<{
  id: string;
  header: string;
  cell: (row: TData) => ReactNode;
  sortKey?: string;
  hideHeader?: boolean;
  className?: string;
}>;

type DataTableProps<TData extends RowData> = Readonly<{
  caption: string;
  columns: readonly DataTableColumn<TData>[];
  page: PageResponse<TData>;
  getRowId: (row: TData) => string;
  onPageChange: (page: number) => void;
  sort?: SortState | null;
  onSortChange?: (key: string) => void;
  isRowMuted?: (row: TData) => boolean;
  renderCard?: (row: TData) => ReactNode;
  empty: ReactNode;
  isPending?: boolean;
  className?: string;
}>;

const features = tableFeatures({});

export function DataTable<TData extends RowData>({
  caption,
  columns,
  page,
  getRowId,
  onPageChange,
  sort = null,
  onSortChange,
  isRowMuted,
  renderCard,
  empty,
  isPending = false,
  className,
}: DataTableProps<TData>) {
  const columnById = useMemo(
    () => new Map(columns.map((column) => [column.id, column])),
    [columns],
  );

  const tableColumns = useMemo(() => {
    const helper = createColumnHelper<typeof features, TData>();

    return columns.map((column) =>
      helper.display({
        id: column.id,
        header: column.header,
        cell: (context) => column.cell(context.row.original),
      }),
    );
  }, [columns]);

  const table = useTable({
    features,
    columns: tableColumns,
    data: page.content,
    getRowId: (row) => getRowId(row),
  });

  const rows = table.getRowModel().rows;

  return (
    <section
      aria-label={caption}
      aria-busy={isPending}
      className={cn("bg-card flex flex-col rounded-xl p-1 md:rounded-2xl", className)}
    >
      {isPending ? (
        <p role="status" className="sr-only">
          Atualizando lista…
        </p>
      ) : null}
      {page.totalElements === 0 ? (
        empty
      ) : rows.length === 0 ? (
        <PageOutOfRange onGoToLastPage={() => onPageChange(Math.max(0, page.totalPages - 1))} />
      ) : (
        <>
          {renderCard && onSortChange ? (
            <MobileSortBar columns={columns} sort={sort} onSortChange={onSortChange} />
          ) : null}
          {renderCard ? (
            <ul className="flex flex-col md:hidden">
              {rows.map((row) => (
                <li
                  key={row.id}
                  className={cn(
                    "border-ink-200 border-b last:border-b-0",
                    isRowMuted?.(row.original) && mutedRowClassName,
                  )}
                >
                  {renderCard(row.original)}
                </li>
              ))}
            </ul>
          ) : null}
          <Table className={cn(renderCard && "hidden md:table")}>
            <caption className="sr-only">{caption}</caption>
            <TableHeader>
              {table.getHeaderGroups().map((group) => (
                <TableRow key={group.id}>
                  {group.headers.map((header) => {
                    const column = columnById.get(header.column.id);
                    const sortKey = column?.sortKey;

                    return (
                      <TableHead
                        key={header.id}
                        scope="col"
                        aria-sort={sortKey ? toAriaSort(sort, sortKey) : undefined}
                        className={column?.className}
                      >
                        {column?.hideHeader ? (
                          <span className="sr-only">{column.header}</span>
                        ) : sortKey && onSortChange ? (
                          <SortButton
                            label={column.header}
                            direction={sort?.key === sortKey ? sort.direction : null}
                            onClick={() => onSortChange(sortKey)}
                          />
                        ) : (
                          column?.header
                        )}
                      </TableHead>
                    );
                  })}
                </TableRow>
              ))}
            </TableHeader>
            <TableBody>
              {rows.map((row) => (
                <TableRow
                  key={row.id}
                  className={cn(isRowMuted?.(row.original) && mutedRowClassName)}
                >
                  {row.getAllCells().map((cell) => (
                    <TableCell key={cell.id} className={columnById.get(cell.column.id)?.className}>
                      <table.FlexRender cell={cell} />
                    </TableCell>
                  ))}
                </TableRow>
              ))}
            </TableBody>
          </Table>
          <DataTablePagination page={page} onPageChange={onPageChange} disabled={isPending} />
        </>
      )}
    </section>
  );
}

type PageOutOfRangeProps = Readonly<{
  onGoToLastPage: () => void;
}>;

function PageOutOfRange({ onGoToLastPage }: PageOutOfRangeProps) {
  return (
    <div className="flex flex-col items-center gap-4 px-4 py-8 text-center">
      <p className="text-h2 text-primary font-semibold">Esta página não tem mais resultados.</p>
      <Button type="button" variant="outline" onClick={onGoToLastPage}>
        Ir para a última página
      </Button>
    </div>
  );
}

type MobileSortBarProps<TData extends RowData> = Readonly<{
  columns: readonly DataTableColumn<TData>[];
  sort: SortState | null;
  onSortChange: (key: string) => void;
}>;

function MobileSortBar<TData extends RowData>({
  columns,
  sort,
  onSortChange,
}: MobileSortBarProps<TData>) {
  const sortable = columns.filter((column) => column.sortKey);

  if (sortable.length === 0) {
    return null;
  }

  return (
    <div
      role="group"
      aria-label="Ordenar por"
      className="flex flex-wrap items-center gap-2 px-3 pt-2 md:hidden"
    >
      <span aria-hidden="true" className="text-caption text-ink-700 font-semibold">
        Ordenar por
      </span>
      {sortable.map((column) => {
        const sortKey = column.sortKey as string;
        const direction = sort?.key === sortKey ? sort.direction : null;

        return (
          <SortButton
            key={column.id}
            label={column.header}
            direction={direction}
            pressed={direction !== null}
            onClick={() => onSortChange(sortKey)}
          />
        );
      })}
    </div>
  );
}

type SortButtonProps = Readonly<{
  label: string;
  direction: "asc" | "desc" | null;
  pressed?: boolean;
  onClick: () => void;
}>;

const directionLabel = { asc: "ordem crescente", desc: "ordem decrescente" } as const;

function SortButton({ label, direction, pressed, onClick }: SortButtonProps) {
  return (
    <button
      type="button"
      aria-pressed={pressed}
      onClick={onClick}
      className="hover:text-primary -mx-2 inline-flex min-h-(--target-min) items-center gap-1 rounded-md px-2 font-semibold"
    >
      {label}
      {direction && pressed !== undefined ? (
        <span className="sr-only">, {directionLabel[direction]}</span>
      ) : null}
      {direction ? (
        <Icon
          name="psif-abrir-lista"
          size="sm"
          className={cn(direction === "asc" && "rotate-180")}
        />
      ) : null}
    </button>
  );
}
