import { describe, expect, it, vi } from "vitest";

import { requestRecordPrint } from "./request-record-print";

const printedAt = "2026-12-21T15:55:52Z";
const apiError = {
  type: "about:blank",
  status: 404,
  title: "Não encontrado",
  detail: "Aluno não encontrado.",
};

function handlers() {
  return { onRegistered: vi.fn(), onRejected: vi.fn(), onException: vi.fn() };
}

describe("requestRecordPrint", () => {
  it("prints only after the print is registered", async () => {
    const events = handlers();
    let finish: (value: { ok: true; data: { printedAt: string } }) => void = () => {};
    const register = () =>
      new Promise<{ ok: true; data: { printedAt: string } }>((resolve) => {
        finish = resolve;
      });

    const request = requestRecordPrint(register, events);
    expect(events.onRegistered).not.toHaveBeenCalled();

    finish({ ok: true, data: { printedAt } });
    await request;
    expect(events.onRegistered).toHaveBeenCalledWith(printedAt);
  });

  it("does not print when the register is refused", async () => {
    const events = handlers();

    await requestRecordPrint(async () => ({ ok: false, error: apiError }), events);

    expect(events.onRejected).toHaveBeenCalledWith(apiError);
    expect(events.onRegistered).not.toHaveBeenCalled();
  });

  it("does not print when the connection fails", async () => {
    const events = handlers();
    const failure = new TypeError("Failed to fetch");

    await requestRecordPrint(() => Promise.reject(failure), events);

    expect(events.onException).toHaveBeenCalledWith(failure);
    expect(events.onRegistered).not.toHaveBeenCalled();
  });
});
