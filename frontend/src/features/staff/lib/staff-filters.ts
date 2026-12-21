import { createLoader, parseAsStringLiteral } from "nuqs/server";

import type { StaffListQuery, StaffStatusFilter } from "@/features/staff/types/staff.types";
import type { ListStaffParams } from "@/generated/api/schemas";
import type { FilterOption } from "@/shared/components/list/filter-pills";
import { LIST_PAGE_SIZE, listSearchParams } from "@/shared/lib/list/list-search-params";

export const STAFF_STATUS_FILTERS = [
  "ATIVOS",
  "INATIVOS",
  "TODOS",
] as const satisfies readonly StaffStatusFilter[];

export const DEFAULT_STAFF_STATUS_FILTER: StaffStatusFilter = "ATIVOS";

export const staffFilterParsers = {
  status: parseAsStringLiteral(STAFF_STATUS_FILTERS).withDefault(DEFAULT_STAFF_STATUS_FILTER),
};

export const staffStatusOptions: readonly FilterOption<StaffStatusFilter>[] = [
  { value: "ATIVOS", label: "Ativos" },
  { value: "INATIVOS", label: "Inativos" },
  { value: "TODOS", label: "Todos" },
];

export function staffStatusFilterLabel(status: StaffStatusFilter): string {
  return staffStatusOptions.find((option) => option.value === status)?.label ?? status;
}

export const loadStaffListParams = createLoader({
  ...listSearchParams,
  ...staffFilterParsers,
});

export function toListStaffParams({ search, status, page }: StaffListQuery): ListStaffParams {
  const params: ListStaffParams = { status, page, size: LIST_PAGE_SIZE };
  const term = search?.trim();

  if (term) {
    params.q = term;
  }

  return params;
}
