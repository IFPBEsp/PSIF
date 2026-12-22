import { describe, expect, it } from "vitest";

import { loadStaffListParams, staffStatusFilterLabel, toListStaffParams } from "./staff-filters";

describe("loadStaffListParams", () => {
  it("defaults to active people on the first page without search", () => {
    expect(loadStaffListParams(new URLSearchParams())).toMatchObject({
      status: "ATIVOS",
      page: 0,
      search: null,
    });
  });

  it.each(["ATIVOS", "INATIVOS", "TODOS"] as const)("reads status %s from the link", (status) => {
    expect(loadStaffListParams(new URLSearchParams({ status })).status).toBe(status);
  });

  it("falls back to active people when the status is invalid", () => {
    expect(loadStaffListParams(new URLSearchParams({ status: "inativos" })).status).toBe("ATIVOS");
  });

  it("reads search and page from the link", () => {
    expect(loadStaffListParams(new URLSearchParams({ search: "ana", page: "1" }))).toMatchObject({
      search: "ana",
      page: 1,
    });
  });
});

describe("staffStatusFilterLabel", () => {
  it("shows the label of each option", () => {
    expect(staffStatusFilterLabel("ATIVOS")).toBe("Ativos");
    expect(staffStatusFilterLabel("INATIVOS")).toBe("Inativos");
    expect(staffStatusFilterLabel("TODOS")).toBe("Todos");
  });
});

describe("toListStaffParams", () => {
  it("sends status, page and the page size, without sort", () => {
    expect(toListStaffParams({ search: null, status: "ATIVOS", page: 0 })).toEqual({
      status: "ATIVOS",
      page: 0,
      size: 20,
    });
  });

  it("sends the search as q", () => {
    expect(toListStaffParams({ search: "assistente@", status: "TODOS", page: 1 })).toEqual({
      q: "assistente@",
      status: "TODOS",
      page: 1,
      size: 20,
    });
  });

  it("leaves out an empty search", () => {
    expect(toListStaffParams({ search: "  ", status: "INATIVOS", page: 0 })).not.toHaveProperty(
      "q",
    );
  });
});
