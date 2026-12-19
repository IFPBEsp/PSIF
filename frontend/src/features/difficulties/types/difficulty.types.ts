export const difficultyTypes = [
  "DISABILITY",
  "DISORDER",
  "LEARNING_DIFFICULTY",
  "OTHER",
] as const;

export type DifficultyType = (typeof difficultyTypes)[number];

export type DifficultyStatus = "ACTIVE" | "INACTIVE";

export type DifficultyStatusFilter = "ATIVOS" | "INATIVOS" | "TODOS";

export type DifficultyTypeFilter = DifficultyType | "TODOS";

export type DifficultyAuditActor = Readonly<{
  id: string;
  name: string;
}>;

export type Difficulty = Readonly<{
  id: string;
  name: string;
  type: DifficultyType;
  description: string;
  characteristics: string | null;
  moreInfo: string | null;
  activeStudentCount: number;
  status: DifficultyStatus;
  createdAt: string;
  createdBy: DifficultyAuditActor | null;
  updatedAt: string | null;
  updatedBy: DifficultyAuditActor | null;
}>;

export type DifficultyOption = Readonly<{
  id: string;
  name: string;
  type: DifficultyType;
  description: string;
}>;

export type DifficultyListQuery = Readonly<{
  page: number;
  search: string | null;
  type: DifficultyTypeFilter;
  status: DifficultyStatusFilter;
}>;

export type DifficultyRequestPayload = Readonly<{
  name: string;
  type: DifficultyType;
  description: string;
  characteristics: string | null;
  moreInfo: string | null;
}>;

export function isDifficultyActive(difficulty: Pick<Difficulty, "status">): boolean {
  return difficulty.status === "ACTIVE";
}
