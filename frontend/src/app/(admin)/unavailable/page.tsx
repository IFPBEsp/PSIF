import { StatePageContainer } from "@/shared/components/layout/state-page-container";
import { UnavailableState } from "@/shared/components/unavailable-state";

export default function UnavailablePage() {
  return (
    <StatePageContainer>
      <UnavailableState />
    </StatePageContainer>
  );
}
