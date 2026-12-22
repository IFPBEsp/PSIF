export const COURSES_PATH = "/courses";
export const NEW_COURSE_PATH = `${COURSES_PATH}/new`;

export function editCoursePath(id: string): string {
  return `${COURSES_PATH}/${id}/edit`;
}
