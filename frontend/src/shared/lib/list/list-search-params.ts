import { createLoader, createParser, parseAsString } from "nuqs/server";

export const LIST_PAGE_SIZE = 20;

const parseAsPageIndex = createParser({
  parse: (value) => {
    const page = Number(value);

    return Number.isSafeInteger(page) && page >= 0 ? page : null;
  },
  serialize: (page) => String(page),
});

export const listSearchParams = {
  page: parseAsPageIndex.withDefault(0),
  search: parseAsString,
  sort: parseAsString,
};

export const loadListSearchParams = createLoader(listSearchParams);
