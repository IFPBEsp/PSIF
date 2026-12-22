import {
  DifficultyResponseStatus,
  DifficultyResponseType,
  type AuditActorResponse,
  type DifficultyOptionResponse,
  type DifficultyRequest,
  type DifficultyResponse,
  type ListDifficultiesStatus,
} from "@/generated/api/schemas";

export type DifficultyType = DifficultyResponseType;

export const difficultyTypes = Object.values(DifficultyResponseType);

export type DifficultyStatusFilter = ListDifficultiesStatus;

export type DifficultyTypeFilter = DifficultyType | "TODOS";

export type Difficulty = Readonly<
  Omit<DifficultyResponse, "createdBy" | "updatedBy"> & {
    createdBy: AuditActorResponse | null;
    updatedBy: AuditActorResponse | null;
  }
>;

export type DifficultyOption = Readonly<DifficultyOptionResponse>;

export type DifficultyRequestPayload = Readonly<Required<DifficultyRequest>>;

export type DifficultyListQuery = Readonly<{
  page: number;
  search: string | null;
  type: DifficultyTypeFilter;
  status: DifficultyStatusFilter;
}>;

export function isDifficultyActive(difficulty: Pick<Difficulty, "status">): boolean {
  return difficulty.status === DifficultyResponseStatus.ACTIVE;
}
