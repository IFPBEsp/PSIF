import { Suspense, type ReactNode } from "react";

import { ProfileHeaderSkeleton } from "@/features/student-profile/components/profile-skeleton";
import { PageContainer } from "@/shared/components/layout/page-container";

type ProfileLayoutProps = Readonly<{
  header: ReactNode;
  title?: string;
  children: ReactNode;
}>;

export function ProfileLayout({ header, title, children }: ProfileLayoutProps) {
  return (
    <PageContainer>
      <Suspense fallback={<ProfileHeaderSkeleton title={title} />}>{header}</Suspense>
      {children}
    </PageContainer>
  );
}
