import { describe, expect, it } from "vitest";

import { formatFileSize } from "./format-file-size";

describe("formatFileSize", () => {
  it("shows megabytes with one decimal in pt-BR", () => {
    expect(formatFileSize(12 * 1024 * 1024)).toBe("12 MB");
    expect(formatFileSize(1.5 * 1024 * 1024)).toBe("1,5 MB");
  });

  it("shows small files in kilobytes, never zero", () => {
    expect(formatFileSize(300 * 1024)).toBe("300 KB");
    expect(formatFileSize(10)).toBe("1 KB");
  });
});
