import "server-only";

import { cookies } from "next/headers";

import { isDifficultyId } from "@/features/difficulties/lib/difficulty-id";
import {
  buildActiveDifficultiesUrl,
  buildDifficultyUrl,
  buildListDifficultiesUrl,
} from "@/features/difficulties/lib/difficulty-list-params";
import type {
  Difficulty,
  DifficultyListQuery,
  DifficultyOption,
} from "@/features/difficulties/types/difficulty.types";
import { isApiError } from "@/shared/lib/api/action-result";
import { authenticatedFetch } from "@/shared/lib/api/authenticated-fetch";
import { readSessionTokens } from "@/shared/lib/api/session-cookies";
import type { PageResponse } from "@/shared/types/page-response";

const NOT_FOUND_STATUS = 404;

export async function listDifficulties(
  query: DifficultyListQuery,
): Promise<PageResponse<Difficulty>> {
  const { data } = await authenticatedFetch<PageResponse<Difficulty>>(
    buildListDifficultiesUrl(query),
    { accessToken: await readAccessToken(), cache: "no-store" },
  );

  return data;
}

export async function listActiveDifficulties(): Promise<DifficultyOption[]> {
  const { data } = await authenticatedFetch<DifficultyOption[]>(buildActiveDifficultiesUrl(), {
    accessToken: await readAccessToken(),
    cache: "no-store",
  });

  return data;
}

export async function findDifficulty(id: string): Promise<Difficulty | null> {
  if (!isDifficultyId(id)) {
    return null;
  }

  try {
    const { data } = await authenticatedFetch<Difficulty>(buildDifficultyUrl(id), {
      accessToken: await readAccessToken(),
      cache: "no-store",
    });

    return data;
  } catch (error) {
    if (isApiError(error) && error.status === NOT_FOUND_STATUS) {
      return null;
    }

    throw error;
  }
}

async function readAccessToken(): Promise<string | undefined> {
  return readSessionTokens(await cookies()).accessToken;
}
