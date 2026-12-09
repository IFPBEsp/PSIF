import type { FileOwnerRef } from "@/features/files/lib/file-owner";

export const fileKeys = {
  all: ["files"] as const,
  owner: (owner: FileOwnerRef) => ["files", owner.ownerType, owner.ownerId] as const,
};
