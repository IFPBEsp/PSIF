import { notFound } from "next/navigation";
import type { SearchParams } from "nuqs/server";

import { requireRouteAccess } from "@/features/auth/api/require-route-access";
import { findDifficulty } from "@/features/difficulties/api/difficulties.queries";
import { DifficultyForm } from "@/features/difficulties/components/difficulty-form";
import {
  DIFFICULTY_RETURN_PARAM,
  editDifficultyPath,
  safeDifficultyListHref,
} from "@/features/difficulties/lib/difficulty-routes";
import { PageContainer } from "@/shared/components/layout/page-container";

type EditDifficultyPageProps = Readonly<{
  params: Promise<{ id: string }>;
  searchParams: Promise<SearchParams>;
}>;

export default async function EditDifficultyPage({
  params,
  searchParams,
}: EditDifficultyPageProps) {
  const { id } = await params;
  const access = await requireRouteAccess(editDifficultyPath(id));

  if (!access.allowed) {
    return null;
  }

  const difficulty = await findDifficulty(id);

  if (!difficulty) {
    notFound();
  }

  const resolvedSearchParams = await searchParams;
  const rawReturn = resolvedSearchParams[DIFFICULTY_RETURN_PARAM];
  const returnHref = safeDifficultyListHref(Array.isArray(rawReturn) ? rawReturn[0] : rawReturn);

  return (
    <PageContainer>
      <DifficultyForm difficulty={difficulty} returnHref={returnHref} />
    </PageContainer>
  );
}
