import { ProfileDataSections } from "@/features/student-profile/components/profile-data-sections";
import { ProfileHistorySections } from "@/features/student-profile/components/profile-history-sections";
import type { StudentProfile } from "@/features/student-profile/types/student-profile.types";

type PersonalDataTabProps = Readonly<{
  profile: StudentProfile;
}>;

export function PersonalDataTab({ profile }: PersonalDataTabProps) {
  return (
    <div className="flex flex-col gap-4">
      <ProfileDataSections profile={profile} />
      {profile.view === "PSYCHOPEDAGOGUE" ? <ProfileHistorySections profile={profile} /> : null}
    </div>
  );
}
