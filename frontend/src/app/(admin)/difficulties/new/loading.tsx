import { DifficultyFormSkeleton } from "@/features/difficulties/components/difficulty-form-skeleton";
import { PageContainer } from "@/shared/components/layout/page-container";

export default function NewDifficultyLoading() {
  return (
    <PageContainer>
      <DifficultyFormSkeleton />
    </PageContainer>
  );
}
