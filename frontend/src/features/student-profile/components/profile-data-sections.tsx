import { FieldList } from "@/features/student-profile/components/field-list";
import { GuardianName } from "@/features/student-profile/components/guardian-name";
import { ProfileSection } from "@/features/student-profile/components/profile-section";
import {
  DIFFICULTIES_TITLE,
  GUARDIANS_TITLE,
  NO_DIFFICULTIES_LABEL,
  NO_GUARDIANS_MESSAGE,
  PERSONAL_DATA_TITLE,
  SCHOOL_DATA_TITLE,
} from "@/features/student-profile/constants/student-profile-messages";
import {
  guardianEntries,
  personalFields,
  schoolFields,
} from "@/features/student-profile/lib/profile-fields";
import type { StudentProfile } from "@/features/student-profile/types/student-profile.types";

type ProfileDataSectionsProps = Readonly<{
  profile: StudentProfile;
}>;

export function ProfileDataSections({ profile }: ProfileDataSectionsProps) {
  const personal = personalFields(profile);
  const guardians = guardianEntries(profile);
  const { difficulties } = profile.header;

  return (
    <>
      {personal.length > 0 ? (
        <ProfileSection title={PERSONAL_DATA_TITLE}>
          <FieldList fields={personal} />
        </ProfileSection>
      ) : null}
      <ProfileSection title={SCHOOL_DATA_TITLE}>
        <FieldList fields={schoolFields(profile.header)} />
      </ProfileSection>
      <ProfileSection title={DIFFICULTIES_TITLE}>
        {difficulties.length > 0 ? (
          <ul className="flex flex-col gap-4">
            {difficulties.map((difficulty) => (
              <li key={difficulty.id}>
                <h3 className="text-h3 text-ink-900 font-semibold">{difficulty.name}</h3>
                <p className="text-body text-ink-700">{difficulty.description}</p>
              </li>
            ))}
          </ul>
        ) : (
          <p className="text-body text-ink-700">{NO_DIFFICULTIES_LABEL}</p>
        )}
      </ProfileSection>
      {guardians ? (
        <ProfileSection title={GUARDIANS_TITLE}>
          {guardians.length > 0 ? (
            <ul className="divide-border flex flex-col divide-y">
              {guardians.map((guardian) => (
                <li key={guardian.key} className="flex flex-col gap-2 py-3 first:pt-0 last:pb-0">
                  <GuardianName guardian={guardian} />
                  {guardian.contacts.length > 0 ? <FieldList fields={guardian.contacts} /> : null}
                </li>
              ))}
            </ul>
          ) : (
            <p className="text-body text-ink-700">{NO_GUARDIANS_MESSAGE}</p>
          )}
        </ProfileSection>
      ) : null}
    </>
  );
}
