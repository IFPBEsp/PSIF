import { describe, expect, it } from "vitest";

import { toListCoursesParams } from "./course-list-params";

describe("toListCoursesParams", () => {
  it("sends status, page and the page size, without sort", () => {
    expect(toListCoursesParams({ search: null, status: "ATIVOS", page: 0 })).toEqual({
      status: "ATIVOS",
      page: 0,
      size: 20,
    });
  });

  it("sends the search as q", () => {
    expect(toListCoursesParams({ search: "inf", status: "TODOS", page: 2 })).toEqual({
      q: "inf",
      status: "TODOS",
      page: 2,
      size: 20,
    });
  });

  it("leaves out an empty search", () => {
    expect(toListCoursesParams({ search: "  ", status: "INATIVOS", page: 0 })).not.toHaveProperty(
      "q",
    );
  });
});
