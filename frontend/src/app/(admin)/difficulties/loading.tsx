import {
  DIFFICULTIES_TITLE,
  DIFFICULTY_COLUMN_HEADERS,
} from "@/features/difficulties/constants/difficulty-messages";
import { PageContainer } from "@/shared/components/layout/page-container";
import { PageHeader } from "@/shared/components/layout/page-header";
import { TableSkeleton, type SkeletonColumn } from "@/shared/components/list/table-skeleton";

const skeletonColumns: readonly SkeletonColumn[] = [
  { id: "name", header: DIFFICULTY_COLUMN_HEADERS.name },
  { id: "type", header: DIFFICULTY_COLUMN_HEADERS.type },
  {
    id: "activeStudentCount",
    header: DIFFICULTY_COLUMN_HEADERS.activeStudentCount,
    className: "text-right",
  },
  { id: "status", header: DIFFICULTY_COLUMN_HEADERS.status },
];

export default function DifficultiesLoading() {
  return (
    <PageContainer>
      <PageHeader title={DIFFICULTIES_TITLE} />
      <TableSkeleton
        columns={skeletonColumns}
        cards
        label="Carregando dificuldades…"
      />
    </PageContainer>
  );
}
