import { describe, expect, it } from "vitest";

import { courseStatusFilterLabel, loadCourseListParams } from "./course-filters";

describe("loadCourseListParams", () => {
  it("defaults to active courses on the first page without search", () => {
    expect(loadCourseListParams(new URLSearchParams())).toMatchObject({
      status: "ATIVOS",
      page: 0,
      search: null,
    });
  });

  it.each(["ATIVOS", "INATIVOS", "TODOS"] as const)("reads status %s from the link", (status) => {
    expect(loadCourseListParams(new URLSearchParams({ status })).status).toBe(status);
  });

  it("falls back to active courses when the status is invalid", () => {
    expect(loadCourseListParams(new URLSearchParams({ status: "ativos" })).status).toBe("ATIVOS");
    expect(loadCourseListParams(new URLSearchParams({ status: "QUALQUER" })).status).toBe("ATIVOS");
  });

  it("reads search and page from the link", () => {
    expect(loadCourseListParams(new URLSearchParams({ search: "tec", page: "2" }))).toMatchObject({
      search: "tec",
      page: 2,
    });
  });
});

describe("courseStatusFilterLabel", () => {
  it("shows the label of each option", () => {
    expect(courseStatusFilterLabel("ATIVOS")).toBe("Ativos");
    expect(courseStatusFilterLabel("INATIVOS")).toBe("Inativos");
    expect(courseStatusFilterLabel("TODOS")).toBe("Todos");
  });
});
