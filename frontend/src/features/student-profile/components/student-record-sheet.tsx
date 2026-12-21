import { ProfileDataSections } from "@/features/student-profile/components/profile-data-sections";
import { ProfileSummary } from "@/features/student-profile/components/profile-summary";
import type { StudentProfile } from "@/features/student-profile/types/student-profile.types";

type StudentRecordSheetProps = Readonly<{
  profile: StudentProfile;
  showPhoto: boolean;
}>;

export function StudentRecordSheet({ profile, showPhoto }: StudentRecordSheetProps) {
  return (
    <>
      <ProfileSummary profile={profile} nameLevel={2} showPhoto={showPhoto} />
      <div className="pt-4">
        <ProfileDataSections profile={profile} />
      </div>
    </>
  );
}
