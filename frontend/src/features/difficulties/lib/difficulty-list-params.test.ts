import { describe, expect, it } from "vitest";

import { getListDifficultiesUrl } from "@/generated/api/dificuldades/dificuldades";

import { toListDifficultiesParams } from "./difficulty-list-params";

describe("toListDifficultiesParams", () => {
  it("trims the search and leaves the type out when it is TODOS", () => {
    const params = toListDifficultiesParams({
      page: 1,
      search: " dislexia ",
      type: "TODOS",
      status: "ATIVOS",
    });

    expect(params).toEqual({ q: "dislexia", status: "ATIVOS", page: 1, size: 20 });
  });

  it("sends the chosen type and leaves a blank search out", () => {
    const params = toListDifficultiesParams({
      page: 0,
      search: "   ",
      type: "DISORDER",
      status: "INATIVOS",
    });

    expect(params).toEqual({ type: "DISORDER", status: "INATIVOS", page: 0, size: 20 });
  });

  it("keeps the names that the API expects in the address", () => {
    const params = toListDifficultiesParams({
      page: 0,
      search: "tdah",
      type: "OTHER",
      status: "TODOS",
    });
    const url = new URL(getListDifficultiesUrl(params), "http://localhost");

    expect(url.pathname).toBe("/difficulties");
    expect(Object.fromEntries(url.searchParams)).toEqual({
      q: "tdah",
      type: "OTHER",
      status: "TODOS",
      page: "0",
      size: "20",
    });
  });
});
