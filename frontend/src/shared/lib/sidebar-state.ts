export const SIDEBAR_COOKIE_NAME = "sidebar_state";

export function sidebarDefaultOpen(cookieValue: string | undefined): boolean | undefined {
  if (cookieValue === "true") {
    return true;
  }

  if (cookieValue === "false") {
    return false;
  }

  return undefined;
}
