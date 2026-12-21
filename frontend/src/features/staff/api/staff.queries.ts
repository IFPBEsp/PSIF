import "server-only";

import { cookies } from "next/headers";

import { isStaffMemberId } from "@/features/staff/lib/staff-routes";
import { toListStaffParams } from "@/features/staff/lib/staff-filters";
import type { StaffListQuery, StaffMember } from "@/features/staff/types/staff.types";
import {
  getGetStaffMemberUrl,
  getListStaffJobTitlesUrl,
  getListStaffUrl,
} from "@/generated/api/equipe/equipe";
import { isApiError } from "@/shared/lib/api/action-result";
import { authenticatedFetch } from "@/shared/lib/api/authenticated-fetch";
import { readSessionTokens } from "@/shared/lib/api/session-cookies";
import type { PageResponse } from "@/shared/types/page-response";

const NOT_FOUND_STATUS = 404;

export async function listStaff(query: StaffListQuery): Promise<PageResponse<StaffMember>> {
  const { data } = await authenticatedFetch<PageResponse<StaffMember>>(
    getListStaffUrl(toListStaffParams(query)),
    { accessToken: await readAccessToken(), cache: "no-store" },
  );

  return data;
}

export async function findStaffMember(id: string): Promise<StaffMember | null> {
  if (!isStaffMemberId(id)) {
    return null;
  }

  try {
    const { data } = await authenticatedFetch<StaffMember>(getGetStaffMemberUrl(id), {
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

export async function listStaffJobTitles(): Promise<string[]> {
  const { data } = await authenticatedFetch<string[]>(getListStaffJobTitlesUrl(), {
    accessToken: await readAccessToken(),
    cache: "no-store",
  });

  return data;
}

async function readAccessToken(): Promise<string | undefined> {
  return readSessionTokens(await cookies()).accessToken;
}
