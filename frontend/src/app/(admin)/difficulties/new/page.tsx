import type { SearchParams } from "nuqs/server";

import { requireRouteAccess } from "@/features/auth/api/require-route-access";
import { DifficultyForm } from "@/features/difficulties/components/difficulty-form";
import {
  DIFFICULTY_RETURN_PARAM,
  NEW_DIFFICULTY_PATH,
  safeDifficultyListHref,
} from "@/features/difficulties/lib/difficulty-routes";
import { PageContainer } from "@/shared/components/layout/page-container";

type NewDifficultyPageProps = Readonly<{
  searchParams: Promise<SearchParams>;
}>;

export default async function NewDifficultyPage({ searchParams }: NewDifficultyPageProps) {
  const access = await requireRouteAccess(NEW_DIFFICULTY_PATH);

  if (!access.allowed) {
    return null;
  }

  const resolvedSearchParams = await searchParams;
  const rawReturn = resolvedSearchParams[DIFFICULTY_RETURN_PARAM];
  const returnHref = safeDifficultyListHref(Array.isArray(rawReturn) ? rawReturn[0] : rawReturn);

  return (
    <PageContainer>
      <DifficultyForm returnHref={returnHref} />
    </PageContainer>
  );
}
