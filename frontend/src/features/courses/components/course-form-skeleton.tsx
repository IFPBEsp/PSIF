import { COURSE_FIELD_LABELS } from "@/features/courses/constants/course-messages";
import { PageHeader } from "@/shared/components/layout/page-header";
import { Skeleton } from "@/shared/components/ui/skeleton";

type CourseFormSkeletonProps = Readonly<{
  title: string;
}>;

export function CourseFormSkeleton({ title }: CourseFormSkeletonProps) {
  return (
    <div className="mx-auto flex w-full max-w-(--w-form) flex-col gap-6">
      <PageHeader title={title} />
      <div className="bg-card flex flex-col gap-6 rounded-xl p-4 md:rounded-2xl md:p-6">
        <p role="status" aria-live="polite" className="text-small text-ink-700">
          Carregando formulário…
        </p>
        {Object.values(COURSE_FIELD_LABELS).map((label) => (
          <div key={label} aria-hidden="true" className="flex flex-col gap-2">
            <span className="text-small text-ink-700 font-semibold">{label}</span>
            <Skeleton className="bg-ink-200 min-h-(--control-min) w-full rounded-lg" />
          </div>
        ))}
      </div>
    </div>
  );
}
