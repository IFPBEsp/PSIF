"use client";

import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";

import {
  deleteStoredFile,
  fetchOwnerFiles,
  uploadOwnerFile,
} from "@/features/files/api/files-client";
import { fileKeys } from "@/features/files/api/files.keys";
import type { FileOwnerRef } from "@/features/files/lib/file-owner";

export function useOwnerFiles(owner: FileOwnerRef) {
  return useQuery({
    queryKey: fileKeys.owner(owner),
    queryFn: () => fetchOwnerFiles(owner),
  });
}

export function useUploadOwnerFile(owner: FileOwnerRef) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (file: File) => uploadOwnerFile(owner, file),
    onSettled: () => queryClient.invalidateQueries({ queryKey: fileKeys.owner(owner) }),
  });
}

export function useDeleteStoredFile(owner: FileOwnerRef) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (fileId: string) => deleteStoredFile(fileId),
    onSettled: () => queryClient.invalidateQueries({ queryKey: fileKeys.owner(owner) }),
  });
}
