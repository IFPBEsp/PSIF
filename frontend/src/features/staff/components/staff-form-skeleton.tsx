import { STAFF_FIELD_LABELS } from "@/features/staff/constants/staff-messages";
import { PageHeader } from "@/shared/components/layout/page-header";
import { Skeleton } from "@/shared/components/ui/skeleton";

type StaffFormSkeletonProps = Readonly<{
  title: string;
  withPassword: boolean;
}>;

export function StaffFormSkeleton({ title, withPassword }: StaffFormSkeletonProps) {
  const labels = [
    STAFF_FIELD_LABELS.name,
    STAFF_FIELD_LABELS.jobTitle,
    STAFF_FIELD_LABELS.email,
    ...(withPassword ? [STAFF_FIELD_LABELS.password] : []),
  ];

  return (
    <div className="mx-auto flex w-full max-w-(--w-form) flex-col gap-6">
      <PageHeader title={title} />
      <div className="bg-card flex flex-col gap-6 rounded-xl p-4 md:rounded-2xl md:p-6">
        <p role="status" aria-live="polite" className="text-small text-ink-700">
          Carregando formulário…
        </p>
        {labels.map((label) => (
          <div key={label} aria-hidden="true" className="flex flex-col gap-2">
            <span className="text-small text-ink-700 font-semibold">{label}</span>
            <Skeleton className="bg-ink-200 min-h-(--control-min) w-full rounded-lg" />
          </div>
        ))}
      </div>
    </div>
  );
}
