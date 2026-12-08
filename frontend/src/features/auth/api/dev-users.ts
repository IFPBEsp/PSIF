import "server-only";

import type { DevUserResponse } from "@/generated/api/schemas";
import { backendFetch } from "@/shared/lib/api/backend-client";

export function listDevUsers(): Promise<DevUserResponse[]> {
  return backendFetch<DevUserResponse[]>("/auth/dev-users", { cache: "no-store" });
}
