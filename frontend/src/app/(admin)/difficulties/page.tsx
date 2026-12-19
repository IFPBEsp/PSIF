import type { SearchParams } from "nuqs/server";

import { requireRouteAccess } from "@/features/auth/api/require-route-access";
import { can } from "@/features/auth/lib/permissions";
import { listDifficulties } from "@/features/difficulties/api/difficulties.queries";
import { CreateDifficultyButton } from "@/features/difficulties/components/create-difficulty-button";
import { DifficultiesList } from "@/features/difficulties/components/difficulties-list";
import {
  DIFFICULTIES_TITLE,
  DIFFICULTY_CREATED_MESSAGE,
  DIFFICULTY_UPDATED_MESSAGE,
} from "@/features/difficulties/constants/difficulty-messages";
import { loadDifficultyListParams } from "@/features/difficulties/lib/difficulty-filters";
import {
  DIFFICULTIES_PATH,
  DIFFICULTY_NOTICE_PARAM,
} from "@/features/difficulties/lib/difficulty-routes";
import { PageContainer } from "@/shared/components/layout/page-container";
import { PageHeader } from "@/shared/components/layout/page-header";

type DifficultiesPageProps = Readonly<{
  searchParams: Promise<SearchParams>;
}>;

function resolveNotice(raw: string | string[] | undefined): string | null {
  const value = Array.isArray(raw) ? raw[0] : raw;
  if (value === "created") {
    return DIFFICULTY_CREATED_MESSAGE;
  }
  if (value === "updated") {
    return DIFFICULTY_UPDATED_MESSAGE;
  }
  return null;
}

export default async function DifficultiesPage({ searchParams }: DifficultiesPageProps) {
  const access = await requireRouteAccess(DIFFICULTIES_PATH);

  if (!access.allowed) {
    return null;
  }

  const resolvedSearchParams = await searchParams;
  const { page, search, type, status } = await loadDifficultyListParams(resolvedSearchParams);
  const difficulties = await listDifficulties({ page, search, type, status });
  const permissions = {
    canCreate: can(access.user, "DIFFICULTIES_CREATE"),
    canUpdate: can(access.user, "DIFFICULTIES_UPDATE"),
    canChangeStatus: can(access.user, "DIFFICULTIES_CHANGE_STATUS"),
  };

  return (
    <PageContainer>
      <PageHeader
        title={DIFFICULTIES_TITLE}
        actions={permissions.canCreate ? <CreateDifficultyButton /> : undefined}
      />
      <DifficultiesList
        page={difficulties}
        permissions={permissions}
        initialNotice={resolveNotice(resolvedSearchParams[DIFFICULTY_NOTICE_PARAM])}
      />
    </PageContainer>
  );
}
