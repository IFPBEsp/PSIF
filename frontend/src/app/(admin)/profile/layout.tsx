import type { ReactNode } from "react";

import { requireRouteAccess } from "@/features/auth/api/require-route-access";
import type { AuthenticatedUser } from "@/features/auth/types/session";
import { getFamilyProfile } from "@/features/student-profile/api/family-profile";
import { ProfileHeader } from "@/features/student-profile/components/profile-header";
import { ProfileLayout } from "@/features/student-profile/components/profile-layout";
import { familyProfileTitle } from "@/features/student-profile/lib/profile-format";
import { OWN_PROFILE_PATH } from "@/features/student-profile/lib/profile-routes";

type OwnProfileLayoutProps = Readonly<{
  children: ReactNode;
}>;

export default async function OwnProfileLayout({ children }: OwnProfileLayoutProps) {
  const access = await requireRouteAccess(OWN_PROFILE_PATH);

  if (!access.allowed) {
    return null;
  }

  const title = familyProfileTitle(access.user.role);

  return (
    <ProfileLayout title={title} header={<OwnProfileHeader user={access.user} title={title} />}>
      {children}
    </ProfileLayout>
  );
}

type OwnProfileHeaderProps = Readonly<{
  user: AuthenticatedUser;
  title: string;
}>;

async function OwnProfileHeader({ user, title }: OwnProfileHeaderProps) {
  const profile = await getFamilyProfile(user);

  return <ProfileHeader profile={profile} user={user} basePath={OWN_PROFILE_PATH} title={title} />;
}
