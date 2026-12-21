import type {
  GuardianProfile,
  PsychopedagogueProfile,
  StudentHeader,
  StudentOwnProfile,
  TeacherProfile,
} from "@/features/student-profile/types/student-profile.types";

const header: StudentHeader = {
  id: "50000000-0000-0000-0000-000000000001",
  name: "João Pedro Silva",
  photoFileId: null,
  schoolClass: {
    courseCode: "TIN",
    courseName: "Técnico em Informática",
    grade: 2,
    schoolYear: 2026,
  },
  difficulties: [
    { id: "d1", name: "Dislexia", description: "Dificuldade persistente na leitura." },
  ],
  status: "ACTIVE",
};

const familyPersonalData = {
  birthDate: "2010-03-10",
  phone: "83988880001",
  address: "Rua das Flores, 100",
  city: "Esperança",
  personalEmail: "joao.pessoal@email.com",
};

const personalData = { ...familyPersonalData, academicEmail: "joao.silva@academico.ifpb.edu.br" };

export const psychopedagogueProfile: PsychopedagogueProfile = {
  view: "PSYCHOPEDAGOGUE",
  header,
  age: 16,
  personalData,
  guardians: [
    {
      id: "g1",
      name: "Maria Silva",
      relationship: "MOTHER",
      phone: "(83) 99111-0001",
      email: "maria.silva@email.com",
    },
    {
      id: "g2",
      name: "José Silva",
      relationship: "FATHER",
      phone: "(83) 99111-0002",
      email: null,
    },
  ],
  classHistory: [],
  guardianHistory: [],
};

export const teacherProfile: TeacherProfile = { view: "TEACHER", header };

export const studentProfile: StudentOwnProfile = {
  view: "STUDENT",
  header,
  age: 16,
  personalData,
  guardians: [{ name: "Maria Silva", relationship: "MOTHER", phone: "(83) 99111-0001" }],
};

export const guardianProfile: GuardianProfile = {
  view: "GUARDIAN",
  header,
  age: 16,
  personalData: familyPersonalData,
  guardians: [{ name: "Maria Silva", relationship: "MOTHER" }],
};
