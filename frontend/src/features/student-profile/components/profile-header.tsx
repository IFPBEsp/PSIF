import { can } from "@/features/auth/lib/permissions";
import type { AuthenticatedUser } from "@/features/auth/types/session";
import { PrintRecordButton } from "@/features/student-profile/components/print-record-button";
import { ProfileSummary } from "@/features/student-profile/components/profile-summary";
import { ProfileTabsNav } from "@/features/student-profile/components/profile-tabs-nav";
import { INACTIVE_STUDENT_MESSAGE } from "@/features/student-profile/constants/student-profile-messages";
import { tabsFor } from "@/features/student-profile/lib/profile-tabs";
import type { StudentProfile } from "@/features/student-profile/types/student-profile.types";
import { Icon } from "@/shared/components/icon";

type ProfileHeaderProps = Readonly<{
  profile: StudentProfile;
  user: AuthenticatedUser;
  basePath: string;
  title?: string;
}>;

export function ProfileHeader({ profile, user, basePath, title }: ProfileHeaderProps) {
  return (
    <div className="flex flex-col gap-4">
      {title ? <h1 className="text-display text-primary font-semibold">{title}</h1> : null}
      {profile.header.status === "INACTIVE" ? (
        <p className="bg-warning-100 text-small text-warning-700 flex items-center gap-3 rounded-xl p-4 font-semibold md:rounded-2xl">
          <Icon name="psif-alerta" size="md" />
          {INACTIVE_STUDENT_MESSAGE}
        </p>
      ) : null}
      <div className="bg-card flex flex-col gap-4 rounded-xl p-4 md:flex-row md:items-start md:justify-between md:rounded-2xl">
        <ProfileSummary profile={profile} nameLevel={title ? 2 : 1} />
        {can(user, "STUDENTS_PRINT_RECORD") ? <PrintRecordButton profile={profile} /> : null}
      </div>
      <ProfileTabsNav tabs={tabsFor(user.role, basePath)} />
    </div>
  );
}
