export const DIFFICULTIES_PATH = "/difficulties";
export const NEW_DIFFICULTY_PATH = "/difficulties/new";

export function editDifficultyPath(id: string): string {
  return `${DIFFICULTIES_PATH}/${id}/edit`;
}
