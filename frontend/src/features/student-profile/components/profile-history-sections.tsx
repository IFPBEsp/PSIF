import { FieldList } from "@/features/student-profile/components/field-list";
import { GuardianName } from "@/features/student-profile/components/guardian-name";
import { ProfileSection } from "@/features/student-profile/components/profile-section";
import {
  CLASS_HISTORY_TITLE,
  GUARDIAN_HISTORY_TITLE,
  NO_CLASS_HISTORY_MESSAGE,
  NO_GUARDIAN_HISTORY_MESSAGE,
} from "@/features/student-profile/constants/student-profile-messages";
import { guardianContactEntry } from "@/features/student-profile/lib/profile-fields";
import { classLabel, periodLabel } from "@/features/student-profile/lib/profile-format";
import type { PsychopedagogueProfile } from "@/features/student-profile/types/student-profile.types";

type ProfileHistorySectionsProps = Readonly<{
  profile: PsychopedagogueProfile;
}>;

export function ProfileHistorySections({ profile }: ProfileHistorySectionsProps) {
  const { classHistory, guardianHistory } = profile;

  return (
    <>
      <ProfileSection title={CLASS_HISTORY_TITLE}>
        {classHistory.length > 0 ? (
          <ul className="flex flex-col gap-3">
            {classHistory.map(({ schoolClass, startedAt, endedAt }) => (
              <li key={startedAt}>
                <p className="text-body text-ink-900 font-semibold">{classLabel(schoolClass)}</p>
                <p className="text-small text-ink-700">{periodLabel(startedAt, endedAt)}</p>
              </li>
            ))}
          </ul>
        ) : (
          <p className="text-body text-ink-700">{NO_CLASS_HISTORY_MESSAGE}</p>
        )}
      </ProfileSection>
      <ProfileSection title={GUARDIAN_HISTORY_TITLE}>
        {guardianHistory.length > 0 ? (
          <ul className="divide-border flex flex-col divide-y">
            {guardianHistory.map(({ guardian, linkedAt, unlinkedAt }) => {
              const entry = guardianContactEntry(guardian);

              return (
                <li
                  key={`${entry.key}-${linkedAt}`}
                  className="flex flex-col gap-2 py-3 first:pt-0 last:pb-0"
                >
                  <GuardianName guardian={entry} />
                  <p className="text-small text-ink-700">{periodLabel(linkedAt, unlinkedAt)}</p>
                  <FieldList fields={entry.contacts} />
                </li>
              );
            })}
          </ul>
        ) : (
          <p className="text-body text-ink-700">{NO_GUARDIAN_HISTORY_MESSAGE}</p>
        )}
      </ProfileSection>
    </>
  );
}
