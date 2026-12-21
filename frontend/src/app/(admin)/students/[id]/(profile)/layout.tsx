import { notFound } from "next/navigation";
import type { ReactNode } from "react";

import { requireRouteAccess } from "@/features/auth/api/require-route-access";
import type { AuthenticatedUser } from "@/features/auth/types/session";
import { getStudentProfile } from "@/features/student-profile/api/student-profile.queries";
import { ProfileHeader } from "@/features/student-profile/components/profile-header";
import { ProfileLayout } from "@/features/student-profile/components/profile-layout";
import { studentProfilePath } from "@/features/student-profile/lib/profile-routes";

type StudentProfileLayoutProps = Readonly<{
  children: ReactNode;
  params: Promise<{ id: string }>;
}>;

export default async function StudentProfileLayout({
  children,
  params,
}: StudentProfileLayoutProps) {
  const { id } = await params;
  const access = await requireRouteAccess(studentProfilePath(id));

  if (!access.allowed) {
    return null;
  }

  return (
    <ProfileLayout header={<StudentProfileHeader id={id} user={access.user} />}>
      {children}
    </ProfileLayout>
  );
}

type StudentProfileHeaderProps = Readonly<{
  id: string;
  user: AuthenticatedUser;
}>;

async function StudentProfileHeader({ id, user }: StudentProfileHeaderProps) {
  const profile = await getStudentProfile(id);

  if (!profile) {
    notFound();
  }

  return <ProfileHeader profile={profile} user={user} basePath={studentProfilePath(id)} />;
}
