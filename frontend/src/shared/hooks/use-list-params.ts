"use client";

import { useQueryStates, type Options, type ParserMap } from "nuqs";
import { useCallback, useMemo, useTransition } from "react";

import { listSearchParams } from "@/shared/lib/list/list-search-params";
import { nextSort, parseSort, serializeSort } from "@/shared/lib/list/sort";

type FilterValues<TFilters extends ParserMap> = {
  [Key in keyof TFilters]: ReturnType<TFilters[Key]["parseServerSide"]>;
};

type FilterUpdate<TFilters extends ParserMap> = {
  [Key in keyof TFilters]?: FilterValues<TFilters>[Key] | null;
};

export function useListParams<TFilters extends ParserMap>(filterParsers: TFilters) {
  const [isPending, startTransition] = useTransition();
  const options: Options = { shallow: false, history: "replace", startTransition };
  const [list, setList] = useQueryStates(listSearchParams, options);
  const [rawFilters, setRawFilters] = useQueryStates(filterParsers, options);

  const filters = rawFilters as FilterValues<TFilters>;
  const setFilters = setRawFilters as (update: FilterUpdate<TFilters>) => Promise<URLSearchParams>;
  const filterKeys = useMemo(
    () => Object.keys(filterParsers) as (keyof TFilters)[],
    [filterParsers],
  );
  const sort = parseSort(list.sort);

  const hasActiveFilters =
    list.search !== null ||
    filterKeys.some((key) => !isDefaultValue(filterParsers[key], filters[key]));

  const setPage = useCallback((page: number) => void setList({ page }), [setList]);

  const setSearch = useCallback(
    (search: string | null) => void setList({ search, page: null }),
    [setList],
  );

  const toggleSort = useCallback(
    (key: string) => void setList({ sort: serializeSort(nextSort(sort, key)), page: null }),
    [setList, sort],
  );

  const setFilter = useCallback(
    <TKey extends keyof TFilters>(key: TKey, value: FilterValues<TFilters>[TKey] | null) => {
      void setFilters({ [key]: value } as FilterUpdate<TFilters>);
      void setList({ page: null });
    },
    [setFilters, setList],
  );

  const clearFilters = useCallback(() => {
    const cleared = Object.fromEntries(filterKeys.map((key) => [key, null]));
    void setFilters(cleared as FilterUpdate<TFilters>);
    void setList({ search: null, page: null });
  }, [filterKeys, setFilters, setList]);

  return {
    page: list.page,
    search: list.search,
    sort,
    filters,
    hasActiveFilters,
    isPending,
    setPage,
    setSearch,
    toggleSort,
    setFilter,
    clearFilters,
  };
}

function isDefaultValue(parser: ParserMap[string], value: unknown): boolean {
  if (value === null || value === undefined) {
    return true;
  }

  if (!("defaultValue" in parser) || parser.defaultValue === undefined) {
    return false;
  }

  return parser.eq(value as never, parser.defaultValue as never);
}
