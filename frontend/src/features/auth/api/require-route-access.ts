import "server-only";

import { getCurrentPathname, getCurrentSession } from "@/features/auth/api/current-user";
import { decideRouteAccess, type RouteAccess } from "@/features/auth/lib/route-access";

export async function requireRouteAccess(pathname?: string): Promise<RouteAccess> {
  const [session, currentPathname] = await Promise.all([
    getCurrentSession(),
    pathname ?? getCurrentPathname(),
  ]);

  return decideRouteAccess(session, currentPathname);
}
