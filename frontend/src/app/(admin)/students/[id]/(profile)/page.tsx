import { notFound } from "next/navigation";

import { requireRouteAccess } from "@/features/auth/api/require-route-access";
import { getStudentProfile } from "@/features/student-profile/api/student-profile.queries";
import { PersonalDataTab } from "@/features/student-profile/components/personal-data-tab";
import { studentProfilePath } from "@/features/student-profile/lib/profile-routes";

type StudentProfilePageProps = Readonly<{
  params: Promise<{ id: string }>;
}>;

export default async function StudentProfilePage({ params }: StudentProfilePageProps) {
  const { id } = await params;
  const access = await requireRouteAccess(studentProfilePath(id));

  if (!access.allowed) {
    return null;
  }

  const profile = await getStudentProfile(id);

  if (!profile) {
    notFound();
  }

  return <PersonalDataTab profile={profile} />;
}
