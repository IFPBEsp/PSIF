import { afterEach, describe, expect, it, vi } from "vitest";

import { isDevAppEnv, isDevEnvironment, isPublicDevEnvironment } from "./app.config";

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

describe("isPublicDevEnvironment", () => {
  afterEach(() => {
    vi.unstubAllEnvs();
  });

  it("reads the environment exposed to the browser", () => {
    vi.stubEnv("NEXT_PUBLIC_APP_ENV", "dev");
    expect(isPublicDevEnvironment()).toBe(true);

    vi.stubEnv("NEXT_PUBLIC_APP_ENV", "production");
    expect(isPublicDevEnvironment()).toBe(false);
  });
});

describe("isDevAppEnv", () => {
  it("accepts dev with surrounding spaces", () => {
    expect(isDevAppEnv(" dev ")).toBe(true);
  });

  it("rejects other values", () => {
    expect(isDevAppEnv("production")).toBe(false);
    expect(isDevAppEnv(undefined)).toBe(false);
  });
});
