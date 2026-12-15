import { ownerSearchParams, type FileOwnerRef } from "@/features/files/lib/file-owner";
import type { StoredFileItem } from "@/features/files/types/file.types";
import { mapApiError } from "@/shared/lib/api/api-error";

const FILES_PATH = "/api/files";

export async function fetchOwnerFiles(owner: FileOwnerRef): Promise<StoredFileItem[]> {
  const response = await fetch(`${FILES_PATH}?${ownerSearchParams(owner)}`, { cache: "no-store" });

  return readJson<StoredFileItem[]>(response);
}

export async function uploadOwnerFile(owner: FileOwnerRef, file: File): Promise<StoredFileItem> {
  const body = new FormData();
  body.append("file", file, file.name);

  const response = await fetch(`${FILES_PATH}?${ownerSearchParams(owner)}`, {
    method: "POST",
    body,
  });

  return readJson<StoredFileItem>(response);
}

export async function deleteStoredFile(fileId: string): Promise<void> {
  const response = await fetch(`${FILES_PATH}/${encodeURIComponent(fileId)}`, { method: "DELETE" });

  if (!response.ok) {
    throw await problemFrom(response);
  }
}

async function readJson<T>(response: Response): Promise<T> {
  if (!response.ok) {
    throw await problemFrom(response);
  }

  return (await response.json()) as T;
}

async function problemFrom(response: Response) {
  try {
    return mapApiError(await response.json(), response.status);
  } catch {
    return mapApiError(undefined, response.status);
  }
}
