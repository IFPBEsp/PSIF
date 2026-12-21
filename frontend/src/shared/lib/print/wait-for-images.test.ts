import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";

import { waitForImages } from "./wait-for-images";

class FakeImage extends EventTarget {
  constructor(readonly complete: boolean) {
    super();
  }
}

async function isSettled(promise: Promise<unknown>) {
  let settled = false;
  void promise.then(() => {
    settled = true;
  });
  await vi.advanceTimersByTimeAsync(0);

  return settled;
}

describe("waitForImages", () => {
  beforeEach(() => {
    vi.useFakeTimers();
  });

  afterEach(() => {
    vi.useRealTimers();
  });

  it("does not wait without pending images", async () => {
    expect(await isSettled(waitForImages([]))).toBe(true);
    expect(await isSettled(waitForImages([new FakeImage(true)]))).toBe(true);
  });

  it("waits until every image loads or fails", async () => {
    const first = new FakeImage(false);
    const second = new FakeImage(false);
    const waiting = waitForImages([first, second]);

    first.dispatchEvent(new Event("load"));
    expect(await isSettled(waiting)).toBe(false);

    second.dispatchEvent(new Event("error"));
    expect(await isSettled(waiting)).toBe(true);
    expect(await waiting).toBe(true);
  });

  it("gives up after the time limit", async () => {
    const waiting = waitForImages([new FakeImage(false)], 3000);

    await vi.advanceTimersByTimeAsync(2999);
    expect(await isSettled(waiting)).toBe(false);

    await vi.advanceTimersByTimeAsync(1);
    expect(await isSettled(waiting)).toBe(true);
    expect(await waiting).toBe(false);
  });
});
