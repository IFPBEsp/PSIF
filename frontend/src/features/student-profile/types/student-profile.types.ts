import type {
  GuardianProfileResponse,
  PsychopedagogueProfileResponse,
  StudentClassResponse,
  StudentHeaderResponse,
  StudentOwnProfileResponse,
  TeacherProfileResponse,
} from "@/generated/api/schemas";

export type StudentHeader = Omit<StudentHeaderResponse, "schoolClass"> & {
  schoolClass: StudentClassResponse | null;
};

type WithHeader<TResponse> = Omit<TResponse, "header"> & { header: StudentHeader };

export type PsychopedagogueProfile = WithHeader<PsychopedagogueProfileResponse>;
export type TeacherProfile = WithHeader<TeacherProfileResponse>;
export type StudentOwnProfile = WithHeader<StudentOwnProfileResponse>;
export type GuardianProfile = WithHeader<GuardianProfileResponse>;

export type StudentProfile =
  PsychopedagogueProfile | TeacherProfile | StudentOwnProfile | GuardianProfile;

export type ProfileField = {
  label: string;
  value: string;
};

export type GuardianEntry = {
  key: string;
  name: string;
  relationship: string;
  contacts: ProfileField[];
};
