import { safeReturnTo } from "@/shared/lib/api/return-to";

export const RETURN_TO_PARAM = "returnTo";

export function resolveListReturn(returnTo: unknown, listPath: string): string {
  const safe = safeReturnTo(returnTo);

  if (!safe) {
    return listPath;
  }

  const [pathname] = safe.split("?");

  return pathname === listPath ? safe : listPath;
}

export function withListReturn(href: string, listHref: string): string {
  const params = new URLSearchParams({ [RETURN_TO_PARAM]: listHref });

  return `${href}?${params.toString()}`;
}
