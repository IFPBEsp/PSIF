import { afterEach, describe, expect, it, vi } from "vitest";

import { isDevEnvironment } from "./app.config";

describe("isDevEnvironment", () => {
  afterEach(() => {
    vi.unstubAllEnvs();
  });

  it("returns true only for dev", () => {
    vi.stubEnv("APP_ENV", "dev");
    expect(isDevEnvironment()).toBe(true);

    vi.stubEnv("APP_ENV", "production");
    expect(isDevEnvironment()).toBe(false);

    vi.stubEnv("APP_ENV", "");
    expect(isDevEnvironment()).toBe(false);
  });
});
