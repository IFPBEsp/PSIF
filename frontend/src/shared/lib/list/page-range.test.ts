import { describe, expect, it } from "vitest";

import { describePageRange } from "./page-range";

describe("describePageRange", () => {
  it("describes the first page", () => {
    expect(describePageRange({ page: 0, size: 20, totalElements: 45 })).toBe(
      "Mostrando 1–20 de 45 resultados",
    );
  });

  it("describes the last partial page", () => {
    expect(describePageRange({ page: 2, size: 20, totalElements: 45 })).toBe(
      "Mostrando 41–45 de 45 resultados",
    );
  });

  it("uses thousands separator and singular", () => {
    expect(describePageRange({ page: 0, size: 20, totalElements: 1234 })).toBe(
      "Mostrando 1–20 de 1.234 resultados",
    );
    expect(describePageRange({ page: 0, size: 20, totalElements: 1 })).toBe(
      "Mostrando 1–1 de 1 resultado",
    );
  });

  it("handles empty lists", () => {
    expect(describePageRange({ page: 0, size: 20, totalElements: 0 })).toBe("Nenhum resultado");
  });
});
