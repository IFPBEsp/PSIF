import { requireRouteAccess } from "@/features/auth/api/require-route-access";
import { getFamilyProfile } from "@/features/student-profile/api/family-profile";
import { PersonalDataTab } from "@/features/student-profile/components/personal-data-tab";
import { OWN_PROFILE_PATH } from "@/features/student-profile/lib/profile-routes";

export default async function OwnProfilePage() {
  const access = await requireRouteAccess(OWN_PROFILE_PATH);

  if (!access.allowed) {
    return null;
  }

  return <PersonalDataTab profile={await getFamilyProfile(access.user)} />;
}
