import { describe, expect, it } from "vitest";

import {
  brDateToIso,
  formatDate,
  formatDateTime,
  formatTime,
  hasBrDateFormat,
  isValidTime,
  maskDate,
  maskTime,
} from "./date";

describe("date formatting", () => {
  it("formats an ISO date without shifting the day", () => {
    expect(formatDate("2026-03-01")).toBe("01/03/2026");
  });

  it("formats an instant in Brasília time", () => {
    expect(formatDate("2026-03-01T02:30:00Z")).toBe("28/02/2026");
    expect(formatTime("2026-03-01T02:30:00Z")).toBe("23:30");
  });

  it("joins date and time", () => {
    expect(formatDateTime("2026-07-10T13:05:00Z")).toBe("10/07/2026 às 10:05");
  });
});

describe("date masks", () => {
  it("masks typed digits as dd/mm/aaaa", () => {
    expect(maskDate("1")).toBe("1");
    expect(maskDate("1203")).toBe("12/03");
    expect(maskDate("12032026999")).toBe("12/03/2026");
    expect(maskDate("12/a03")).toBe("12/03");
  });

  it("masks typed digits as hh:mm", () => {
    expect(maskTime("9")).toBe("9");
    expect(maskTime("0930")).toBe("09:30");
    expect(maskTime("093055")).toBe("09:30");
  });
});

describe("date parsing", () => {
  it("converts a valid dd/mm/aaaa date to ISO", () => {
    expect(brDateToIso("29/02/2028")).toBe("2028-02-29");
  });

  it("checks the dd/mm/aaaa format without checking the calendar", () => {
    expect(hasBrDateFormat("31/04/2026")).toBe(true);
    expect(hasBrDateFormat("1/1/2026")).toBe(false);
  });

  it("rejects impossible dates", () => {
    expect(brDateToIso("29/02/2027")).toBeNull();
    expect(brDateToIso("31/04/2026")).toBeNull();
    expect(brDateToIso("1/1/2026")).toBeNull();
  });

  it("validates 24-hour times", () => {
    expect(isValidTime("23:59")).toBe(true);
    expect(isValidTime("24:00")).toBe(false);
    expect(isValidTime("9:30")).toBe(false);
  });
});
