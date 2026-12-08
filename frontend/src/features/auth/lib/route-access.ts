import { canAccessRoute } from "@/config/route-access.config";
import type { AuthenticatedUser, CurrentSession } from "@/features/auth/types/session";

export type RouteAccess = { allowed: true; user: AuthenticatedUser } | { allowed: false };

export function decideRouteAccess(session: CurrentSession, pathname: string): RouteAccess {
  if (session.status !== "authenticated" || !canAccessRoute(session.user, pathname)) {
    return { allowed: false };
  }

  return { allowed: true, user: session.user };
}
