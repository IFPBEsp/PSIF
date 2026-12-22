"use client";

import { useRouter } from "next/navigation";
import { useCallback, useMemo, useState } from "react";

import { CreateDifficultyButton } from "@/features/difficulties/components/create-difficulty-button";
import {
  DifficultyCard,
  buildDifficultyColumns,
} from "@/features/difficulties/components/difficulties-columns";
import { DifficultyNotice } from "@/features/difficulties/components/difficulty-notice";
import {
  DifficultyRowActions,
  type DifficultyStatusChange,
} from "@/features/difficulties/components/difficulty-row-actions";
import {
  DifficultyStatusConfirm,
  type DifficultyStatusTarget,
} from "@/features/difficulties/components/difficulty-status-confirm";
import {
  DIFFICULTIES_EMPTY_MESSAGE,
  DIFFICULTIES_FILTERED_EMPTY_MESSAGE,
  DIFFICULTIES_LIST_CAPTION,
  DIFFICULTIES_SEARCH_LABEL,
  DIFFICULTIES_STATUS_FILTER_LABEL,
  DIFFICULTIES_TYPE_FILTER_LABEL,
} from "@/features/difficulties/constants/difficulty-messages";
import {
  DEFAULT_DIFFICULTY_STATUS_FILTER,
  DEFAULT_DIFFICULTY_TYPE_FILTER,
  difficultyFilterParsers,
  difficultyStatusFilterLabel,
  difficultyStatusOptions,
  difficultyTypeFilterLabel,
  difficultyTypeFilterOptions,
} from "@/features/difficulties/lib/difficulty-filters";
import {
  DIFFICULTIES_PATH,
  editDifficultyPath,
  withDifficultyReturn,
} from "@/features/difficulties/lib/difficulty-routes";
import {
  isDifficultyActive,
  type Difficulty,
  type DifficultyTypeFilter,
} from "@/features/difficulties/types/difficulty.types";
import { ActiveFilters, type ActiveFilter } from "@/shared/components/list/active-filters";
import { DataTable } from "@/shared/components/list/data-table";
import { FilterPills } from "@/shared/components/list/filter-pills";
import { ListEmptyState } from "@/shared/components/list/list-empty-state";
import { SearchInput } from "@/shared/components/list/search-input";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/components/ui/select";
import { useListParams } from "@/shared/hooks/use-list-params";
import type { PageResponse } from "@/shared/types/page-response";

export type DifficultyPermissions = Readonly<{
  canCreate: boolean;
  canUpdate: boolean;
  canChangeStatus: boolean;
}>;

type DifficultiesListProps = Readonly<{
  page: PageResponse<Difficulty>;
  permissions: DifficultyPermissions;
  initialNotice?: string | null;
}>;

export function DifficultiesList({
  page,
  permissions,
  initialNotice = null,
}: DifficultiesListProps) {
  const router = useRouter();
  const list = useListParams(difficultyFilterParsers);
  const [target, setTarget] = useState<DifficultyStatusTarget | null>(null);
  const [confirmOpen, setConfirmOpen] = useState(false);
  const [notice, setNotice] = useState<string | null>(initialNotice);
  const { canUpdate, canChangeStatus } = permissions;

  const currentListHref = useMemo(() => {
    const params = new URLSearchParams();
    if (list.page > 0) {
      params.set("page", String(list.page));
    }
    if (list.search !== null) {
      params.set("search", list.search);
    }
    if (list.filters.type !== DEFAULT_DIFFICULTY_TYPE_FILTER) {
      params.set("type", list.filters.type);
    }
    if (list.filters.status !== DEFAULT_DIFFICULTY_STATUS_FILTER) {
      params.set("status", list.filters.status);
    }
    const query = params.toString();
    return query.length > 0 ? `${DIFFICULTIES_PATH}?${query}` : DIFFICULTIES_PATH;
  }, [list.page, list.search, list.filters.type, list.filters.status]);

  const openStatusChange = useCallback((difficulty: Difficulty, change: DifficultyStatusChange) => {
    setTarget({ difficulty, change });
    setConfirmOpen(true);
  }, []);

  const renderActions = useCallback(
    (difficulty: Difficulty) => (
      <DifficultyRowActions
        difficulty={difficulty}
        editHref={
          canUpdate
            ? withDifficultyReturn(editDifficultyPath(difficulty.id), currentListHref)
            : null
        }
        onChangeStatus={canChangeStatus ? openStatusChange : null}
      />
    ),
    [canUpdate, canChangeStatus, currentListHref, openStatusChange],
  );

  const hasActions = canUpdate || canChangeStatus;
  const columns = useMemo(
    () => buildDifficultyColumns(hasActions ? renderActions : null),
    [hasActions, renderActions],
  );

  const activeFilters: ActiveFilter[] = [];

  if (list.search !== null) {
    activeFilters.push({
      id: "search",
      label: `Busca: ${list.search}`,
      onRemove: () => list.setSearch(null),
    });
  }

  if (list.filters.type !== DEFAULT_DIFFICULTY_TYPE_FILTER) {
    activeFilters.push({
      id: "type",
      label: `${DIFFICULTIES_TYPE_FILTER_LABEL}: ${difficultyTypeFilterLabel(list.filters.type)}`,
      onRemove: () => list.setFilter("type", null),
    });
  }

  if (list.filters.status !== DEFAULT_DIFFICULTY_STATUS_FILTER) {
    activeFilters.push({
      id: "status",
      label: `${DIFFICULTIES_STATUS_FILTER_LABEL}: ${difficultyStatusFilterLabel(list.filters.status)}`,
      onRemove: () => list.setFilter("status", null),
    });
  }

  function handleDismissNotice() {
    setNotice(null);
    if (initialNotice) {
      router.replace(currentListHref, { scroll: false });
    }
  }

  return (
    <div className="flex flex-col gap-4">
      <DifficultyNotice message={notice} onDismiss={handleDismissNotice} />
      <div className="flex flex-col gap-3 md:flex-row md:items-center md:justify-between">
        <div className="flex flex-col gap-3 md:flex-row md:items-center">
          <SearchInput
            value={list.search}
            onSearch={list.setSearch}
            label={DIFFICULTIES_SEARCH_LABEL}
            className="md:w-(--w-aside)"
          />
          <Select
            value={list.filters.type}
            onValueChange={(value) =>
              list.setFilter(
                "type",
                value === DEFAULT_DIFFICULTY_TYPE_FILTER ? null : (value as DifficultyTypeFilter),
              )
            }
          >
            <SelectTrigger
              size="sm"
              aria-label={DIFFICULTIES_TYPE_FILTER_LABEL}
              className="md:w-56"
            >
              <SelectValue placeholder={DIFFICULTIES_TYPE_FILTER_LABEL} />
            </SelectTrigger>
            <SelectContent>
              {difficultyTypeFilterOptions.map((option) => (
                <SelectItem key={option.value} value={option.value}>
                  {option.label}
                </SelectItem>
              ))}
            </SelectContent>
          </Select>
        </div>
        <FilterPills
          label={DIFFICULTIES_STATUS_FILTER_LABEL}
          options={difficultyStatusOptions}
          value={list.filters.status}
          onChange={(status) => list.setFilter("status", status)}
        />
      </div>
      <ActiveFilters filters={activeFilters} onClearAll={list.clearFilters} />
      <DataTable
        caption={DIFFICULTIES_LIST_CAPTION}
        columns={columns}
        page={page}
        getRowId={(difficulty) => difficulty.id}
        onPageChange={list.setPage}
        isRowMuted={(difficulty) => !isDifficultyActive(difficulty)}
        renderCard={(difficulty) => (
          <DifficultyCard
            difficulty={difficulty}
            actions={hasActions ? renderActions(difficulty) : null}
          />
        )}
        isPending={list.isPending}
        empty={
          <ListEmptyState
            filtered={list.hasActiveFilters}
            emptyTitle={DIFFICULTIES_EMPTY_MESSAGE}
            filteredTitle={DIFFICULTIES_FILTERED_EMPTY_MESSAGE}
            action={permissions.canCreate ? <CreateDifficultyButton /> : undefined}
            onClearFilters={list.clearFilters}
          />
        }
      />
      <DifficultyStatusConfirm
        target={target}
        open={confirmOpen}
        onOpenChange={setConfirmOpen}
        onSuccess={setNotice}
      />
    </div>
  );
}
