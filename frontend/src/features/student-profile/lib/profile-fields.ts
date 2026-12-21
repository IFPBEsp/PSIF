import { NOT_INFORMED_LABEL } from "@/features/student-profile/constants/student-profile-messages";
import {
  ageLabel,
  classLabel,
  difficultiesLabel,
  gradeLabel,
  relationshipLabel,
} from "@/features/student-profile/lib/profile-format";
import type {
  GuardianEntry,
  ProfileField,
  StudentHeader,
  StudentProfile,
} from "@/features/student-profile/types/student-profile.types";
import type { GuardianContactResponse } from "@/generated/api/schemas";
import { formatDate } from "@/shared/utils/date";
import { maskPhone } from "@/shared/utils/phone";

export function headerFields(profile: StudentProfile): ProfileField[] {
  const { schoolClass, difficulties } = profile.header;

  return [
    ...(profile.view === "TEACHER" ? [] : [{ label: "Idade", value: ageLabel(profile.age) }]),
    ...(schoolClass
      ? [
          { label: "Curso", value: schoolClass.courseName },
          { label: "Série", value: gradeLabel(schoolClass.grade) },
        ]
      : []),
    { label: "Turma", value: classLabel(schoolClass) },
    { label: "Dificuldades", value: difficultiesLabel(difficulties) },
  ];
}

export function schoolFields({ schoolClass }: StudentHeader): ProfileField[] {
  if (!schoolClass) {
    return [{ label: "Turma", value: classLabel(null) }];
  }

  return [
    { label: "Curso", value: schoolClass.courseName },
    { label: "Série", value: gradeLabel(schoolClass.grade) },
    { label: "Turma", value: classLabel(schoolClass) },
    { label: "Ano letivo", value: String(schoolClass.schoolYear) },
  ];
}

export function personalFields(profile: StudentProfile): ProfileField[] {
  if (profile.view === "TEACHER") {
    return [];
  }

  const { birthDate, phone, address, city, personalEmail } = profile.personalData;
  const fields: ProfileField[] = [
    { label: "Data de nascimento", value: formatDate(birthDate) },
    phoneField(phone),
    { label: "Endereço", value: address || NOT_INFORMED_LABEL },
    { label: "Cidade", value: city },
    { label: "E-mail pessoal", value: personalEmail || NOT_INFORMED_LABEL },
  ];

  if (profile.view !== "GUARDIAN") {
    fields.push({ label: "E-mail acadêmico", value: profile.personalData.academicEmail });
  }

  return fields;
}

export function guardianEntries(profile: StudentProfile): GuardianEntry[] | null {
  switch (profile.view) {
    case "TEACHER":
      return null;
    case "PSYCHOPEDAGOGUE":
      return profile.guardians.map(guardianContactEntry);
    case "STUDENT":
      return profile.guardians.map(({ name, relationship, phone }, position) => ({
        key: `${position}-${name}`,
        name,
        relationship: relationshipLabel(relationship),
        contacts: [phoneField(phone)],
      }));
    case "GUARDIAN":
      return profile.guardians.map(({ name, relationship }, position) => ({
        key: `${position}-${name}`,
        name,
        relationship: relationshipLabel(relationship),
        contacts: [],
      }));
  }
}

export function guardianContactEntry(guardian: GuardianContactResponse): GuardianEntry {
  return {
    key: guardian.id,
    name: guardian.name,
    relationship: relationshipLabel(guardian.relationship),
    contacts: [
      phoneField(guardian.phone),
      { label: "E-mail", value: guardian.email || NOT_INFORMED_LABEL },
    ],
  };
}

function phoneField(phone: string | null): ProfileField {
  return { label: "Telefone", value: phone ? maskPhone(phone) : NOT_INFORMED_LABEL };
}
