import type { CSSProperties, ReactNode } from "react";

import { isDevEnvironment } from "@/config/app.config";
import { navigationGroups } from "@/config/navigation.config";
import { getCurrentPathname, getCurrentSession } from "@/features/auth/api/current-user";
import { SessionStatePanel } from "@/features/auth/components/session-state-panel";
import { SessionStateScreen } from "@/features/auth/components/session-state-screen";
import { loginPath } from "@/features/auth/lib/session-state-content";
import { can } from "@/features/auth/lib/permissions";
import { AccessDeniedState } from "@/shared/components/access-denied-state";
import { AppBreadcrumbs } from "@/shared/components/layout/app-breadcrumbs";
import { AppHeader } from "@/shared/components/layout/app-header";
import { AppSidebar } from "@/shared/components/layout/app-sidebar";
import { SidebarInset, SidebarProvider } from "@/shared/components/ui/sidebar";

type AdminLayoutProps = Readonly<{
  children: ReactNode;
}>;

function routeRequiresPermission(pathname: string): string | undefined {
  for (const group of navigationGroups) {
    for (const item of group) {
      if (item.href === "/" ? pathname === "/" : pathname === item.href || pathname.startsWith(`${item.href}/`)) {
        return item.permission;
      }
    }
  }
  return undefined;
}

export default async function AdminLayout({ children }: AdminLayoutProps) {
  const [session, pathname] = await Promise.all([getCurrentSession(), getCurrentPathname()]);
  const loginHref = loginPath(pathname, isDevEnvironment());

  if (session.status !== "authenticated") {
    return <SessionStateScreen state={session.status} loginHref={loginHref} />;
  }

  const requiredPermission = routeRequiresPermission(pathname);
  const accessDenied =
    requiredPermission !== undefined && !can(session.user, requiredPermission);

  return (
    <SidebarProvider
      style={
        {
          "--sidebar-width": "var(--w-sidebar)",
          "--sidebar-width-icon": "calc(var(--target-min) + var(--sp-6))",
        } as CSSProperties
      }
    >
      <a
        href="#conteudo"
        className="text-small text-primary-foreground bg-primary sr-only rounded-lg px-4 py-3 focus:not-sr-only focus:fixed focus:top-4 focus:left-4 focus:z-(--z-modal)"
      >
        Pular para o conteúdo
      </a>
      <AppSidebar user={session.user} loginHref={loginHref} />
      <SidebarInset id="conteudo" tabIndex={-1}>
        <AppHeader />
        <AppBreadcrumbs />
        {accessDenied ? (
          <AccessDeniedState />
        ) : session.user.status === "AWAITING_FIRST_ACCESS" ? (
          <SessionStatePanel state="first-access-required" loginHref={loginHref} />
        ) : (
          children
        )}
      </SidebarInset>
    </SidebarProvider>
  );
}
