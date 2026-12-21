import type { ProfileField } from "@/features/student-profile/types/student-profile.types";

type FieldListProps = Readonly<{
  fields: readonly ProfileField[];
}>;

export function FieldList({ fields }: FieldListProps) {
  return (
    <dl className="grid gap-x-6 gap-y-3 sm:grid-cols-2 lg:grid-cols-3 print:grid-cols-2">
      {fields.map((field) => (
        <div key={field.label} className="min-w-0">
          <dt className="text-caption text-ink-700">{field.label}</dt>
          <dd className="text-body text-ink-900 wrap-break-word">{field.value}</dd>
        </div>
      ))}
    </dl>
  );
}
