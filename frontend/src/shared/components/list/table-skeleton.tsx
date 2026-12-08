import { Skeleton } from "@/shared/components/ui/skeleton";
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/shared/components/ui/table";
import { cn } from "@/shared/lib/cn";

export type SkeletonColumn = Readonly<{
  id: string;
  header: string;
  className?: string;
}>;

const DEFAULT_ROWS = 5;

type TableSkeletonProps = Readonly<{
  columns: readonly SkeletonColumn[];
  rows?: number;
  label?: string;
  cards?: boolean;
  className?: string;
}>;

export function TableSkeleton({
  columns,
  rows = DEFAULT_ROWS,
  label = "Carregando lista…",
  cards = false,
  className,
}: TableSkeletonProps) {
  const rowKeys = Array.from({ length: rows }, (_, index) => `skeleton-row-${index}`);

  return (
    <div className={cn("bg-card flex flex-col gap-2 rounded-xl p-1 md:rounded-2xl", className)}>
      <p role="status" aria-live="polite" className="text-small text-ink-700 px-4 pt-3">
        {label}
      </p>
      {cards ? (
        <ul aria-hidden="true" className="flex flex-col md:hidden">
          {rowKeys.map((rowKey) => (
            <li
              key={rowKey}
              className="border-ink-200 flex flex-col gap-2 border-b p-4 last:border-b-0"
            >
              <Skeleton className="bg-ink-200 h-4 w-3/4 rounded-md" />
              <Skeleton className="bg-ink-200 h-3 w-1/2 rounded-md" />
            </li>
          ))}
        </ul>
      ) : null}
      <Table aria-busy="true" className={cn(cards && "hidden md:table")}>
        <TableHeader>
          <TableRow>
            {columns.map((column) => (
              <TableHead key={column.id} className={column.className}>
                {column.header}
              </TableHead>
            ))}
          </TableRow>
        </TableHeader>
        <TableBody>
          {rowKeys.map((rowKey) => (
            <TableRow key={rowKey} className="hover:bg-transparent">
              {columns.map((column) => (
                <TableCell key={column.id} className={column.className}>
                  <Skeleton className="bg-ink-200 h-4 w-3/4 rounded-md" />
                </TableCell>
              ))}
            </TableRow>
          ))}
        </TableBody>
      </Table>
    </div>
  );
}
