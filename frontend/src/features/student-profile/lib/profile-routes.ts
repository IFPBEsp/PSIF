export const OWN_PROFILE_PATH = "/profile";

export function studentProfilePath(id: string): string {
  return `/students/${id}`;
}
