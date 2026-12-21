import { ProfileSection } from "@/features/student-profile/components/profile-section";
import {
  DIFFICULTIES_TITLE,
  SCHOOL_DATA_TITLE,
} from "@/features/student-profile/constants/student-profile-messages";
import { Skeleton } from "@/shared/components/ui/skeleton";

type ProfileHeaderSkeletonProps = Readonly<{
  title?: string;
}>;

export function ProfileHeaderSkeleton({ title }: ProfileHeaderSkeletonProps) {
  return (
    <div className="flex flex-col gap-4">
      {title ? <h1 className="text-display text-primary font-semibold">{title}</h1> : null}
      <div className="bg-card flex flex-col gap-4 rounded-xl p-4 sm:flex-row md:rounded-2xl">
        <Skeleton className="size-(--avatar-md) shrink-0 rounded-full" />
        <div className="flex flex-1 flex-col gap-3">
          <Skeleton className="h-6 w-48 max-w-full" />
          <Skeleton className="h-10 w-full" />
        </div>
      </div>
      <Skeleton className="h-(--target-min) w-56 max-w-full" />
    </div>
  );
}

export function PersonalDataTabSkeleton() {
  return (
    <div role="status" className="flex flex-col gap-4">
      <span className="sr-only">Carregando…</span>
      {[SCHOOL_DATA_TITLE, DIFFICULTIES_TITLE].map((title) => (
        <ProfileSection key={title} title={title}>
          <Skeleton className="h-16 w-full" />
        </ProfileSection>
      ))}
    </div>
  );
}
