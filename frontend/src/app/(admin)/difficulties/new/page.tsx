import type { SearchParams } from "nuqs/server";

import { requireRouteAccess } from "@/features/auth/api/require-route-access";
import { DifficultyForm } from "@/features/difficulties/components/difficulty-form";
import {
  DIFFICULTIES_PATH,
  NEW_DIFFICULTY_PATH,
} from "@/features/difficulties/lib/difficulty-routes";
import { PageContainer } from "@/shared/components/layout/page-container";
import { RETURN_TO_PARAM, resolveListReturn } from "@/shared/lib/list/list-return";

type NewDifficultyPageProps = Readonly<{
  searchParams: Promise<SearchParams>;
}>;

export default async function NewDifficultyPage({ searchParams }: NewDifficultyPageProps) {
  const access = await requireRouteAccess(NEW_DIFFICULTY_PATH);

  if (!access.allowed) {
    return null;
  }

  const returnHref = resolveListReturn((await searchParams)[RETURN_TO_PARAM], DIFFICULTIES_PATH);

  return (
    <PageContainer>
      <DifficultyForm returnHref={returnHref} />
    </PageContainer>
  );
}
