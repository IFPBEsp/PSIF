const RSC_PARAM = "_rsc";
const RETURN_TO_BASE_URL = "http://x";
const LAST_CONTROL_CHARACTER_CODE = 0x1f;

export function buildReturnTo(pathname: string, search: string): string {
  const params = new URLSearchParams(search);
  params.delete(RSC_PARAM);

  const query = params.toString();

  return query ? `${pathname}?${query}` : pathname;
}

export function safeReturnTo(returnTo: unknown): string | null {
  if (
    typeof returnTo !== "string" ||
    !returnTo.startsWith("/") ||
    returnTo.startsWith("//") ||
    returnTo.includes("\\") ||
    hasControlCharacter(returnTo)
  ) {
    return null;
  }

  const base = new URL(RETURN_TO_BASE_URL);
  let url: URL;

  try {
    url = new URL(returnTo, base);
  } catch {
    return null;
  }

  if (url.origin !== base.origin) {
    return null;
  }

  return `${url.pathname}${url.search}`;
}

function hasControlCharacter(value: string): boolean {
  for (let index = 0; index < value.length; index += 1) {
    if (value.charCodeAt(index) <= LAST_CONTROL_CHARACTER_CODE) {
      return true;
    }
  }

  return false;
}
