import { describe, expect, it, vi } from "vitest";

import { openPrintDialog } from "./open-print-dialog";

class FakeWindow extends EventTarget {
  constructor(readonly print: () => void) {
    super();
  }
}

function handlers() {
  return { onOpened: vi.fn(), onError: vi.fn(), onDismiss: vi.fn() };
}

describe("openPrintDialog", () => {
  it("releases the screen without waiting for afterprint", () => {
    const target = new FakeWindow(vi.fn());
    const events = handlers();

    openPrintDialog(target, events);

    expect(target.print).toHaveBeenCalledOnce();
    expect(events.onOpened).toHaveBeenCalledOnce();
    expect(events.onDismiss).not.toHaveBeenCalled();
  });

  it("keeps the document after an early afterprint", () => {
    const target = new FakeWindow(vi.fn());
    const events = handlers();

    openPrintDialog(target, events);
    target.dispatchEvent(new Event("afterprint"));

    expect(events.onDismiss).not.toHaveBeenCalled();
  });

  it.each(["pointerdown", "keydown"])("dismisses the document once on %s", (type) => {
    const target = new FakeWindow(vi.fn());
    const events = handlers();

    openPrintDialog(target, events);
    target.dispatchEvent(new Event(type));
    target.dispatchEvent(new Event("pointerdown"));

    expect(events.onDismiss).toHaveBeenCalledOnce();
  });

  it("reports a print that could not open", () => {
    const error = new Error("blocked");
    const target = new FakeWindow(() => {
      throw error;
    });
    const events = handlers();

    openPrintDialog(target, events);

    expect(events.onError).toHaveBeenCalledWith(error);
    expect(events.onOpened).not.toHaveBeenCalled();
  });

  it("stops listening after the cleanup", () => {
    const target = new FakeWindow(vi.fn());
    const events = handlers();

    openPrintDialog(target, events)();
    target.dispatchEvent(new Event("keydown"));

    expect(events.onDismiss).not.toHaveBeenCalled();
  });
});
