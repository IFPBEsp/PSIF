export const THEME_STORAGE_KEY = "theme";

export const DARK_THEME_CLASS = "dark";

export const DARK_COLOR_SCHEME_QUERY = "(prefers-color-scheme: dark)";

const DARK_THEME = "dark";
const LIGHT_THEME = "light";

export function isDarkTheme(storedTheme: string | null, systemPrefersDark: boolean): boolean {
  if (storedTheme === DARK_THEME) {
    return true;
  }

  if (storedTheme === LIGHT_THEME) {
    return false;
  }

  return systemPrefersDark;
}
