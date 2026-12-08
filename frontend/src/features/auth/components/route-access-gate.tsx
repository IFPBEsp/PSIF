"use client";

import { usePathname } from "next/navigation";
import type { ReactNode } from "react";

import { canAccessRoute } from "@/config/route-access.config";
import type { AuthenticatedUser } from "@/features/auth/types/session";
import { AccessDeniedPage } from "@/features/auth/components/access-denied-page";

type RouteAccessGateProps = Readonly<
  Pick<AuthenticatedUser, "role" | "permissions"> & {
    children: ReactNode;
  }
>;

export function RouteAccessGate({ role, permissions, children }: RouteAccessGateProps) {
  const pathname = usePathname();

  return canAccessRoute({ role, permissions }, pathname) ? children : <AccessDeniedPage />;
}
