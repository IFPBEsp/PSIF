import { AccessDeniedState } from "@/shared/components/access-denied-state";
import { StatePageContainer } from "@/shared/components/layout/state-page-container";

export function AccessDeniedPage() {
  return (
    <StatePageContainer>
      <AccessDeniedState />
    </StatePageContainer>
  );
}
