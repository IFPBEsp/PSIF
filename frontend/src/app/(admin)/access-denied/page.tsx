import { PageContainer } from "@/shared/components/layout/page-container";
import { AccessDeniedState } from "@/shared/components/access-denied-state";

export default function AccessDeniedPage() {
  return (
    <PageContainer>
      <AccessDeniedState />
    </PageContainer>
  );
}
