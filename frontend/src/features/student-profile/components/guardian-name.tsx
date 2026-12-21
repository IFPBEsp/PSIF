import type { GuardianEntry } from "@/features/student-profile/types/student-profile.types";

type GuardianNameProps = Readonly<{
  guardian: GuardianEntry;
}>;

export function GuardianName({ guardian }: GuardianNameProps) {
  return (
    <p className="text-body text-ink-900">
      <span className="font-semibold">{guardian.name}</span>
      <span className="text-ink-700"> ({guardian.relationship})</span>
    </p>
  );
}
