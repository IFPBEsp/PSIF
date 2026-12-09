import { cookies } from "next/headers";
import { redirect } from "next/navigation";
import type { CSSProperties, ReactNode } from "react";

import { isDevEnvironment } from "@/config/app.config";
import {
  getCurrentPathname,
  getCurrentReturnTo,
  getCurrentSession,
} from "@/features/auth/api/current-user";
import { AppSidebar } from "@/features/auth/components/app-sidebar";
import { RouteAccessGate } from "@/features/auth/components/route-access-gate";
import { SessionStatePanel } from "@/features/auth/components/session-state-panel";
import { SessionStateScreen } from "@/features/auth/components/session-state-screen";
import { UserMenu } from "@/features/auth/components/user-menu";
import { SelectedStudentHeader } from "@/features/guardian-students/components/selected-student-header";
import { GUARDIAN_ROLE } from "@/features/guardian-students/constants/guardian-student.constants";
import { isLoginPath, loginPath } from "@/features/auth/lib/session-state-content";
import { AppBreadcrumbs } from "@/shared/components/layout/app-breadcrumbs";
import { AppHeader } from "@/shared/components/layout/app-header";
import { PublicStateShell } from "@/shared/components/layout/public-state-shell";
import { NotFoundState } from "@/shared/components/not-found-state";
import { SidebarInset, SidebarProvider } from "@/shared/components/ui/sidebar";
import { SIDEBAR_COOKIE_NAME, sidebarDefaultOpen } from "@/shared/lib/sidebar-state";

type AdminLayoutProps = Readonly<{
  children: ReactNode;
}>;

const MAIN_CONTENT_ID = "conteudo";

export default async function AdminLayout({ children }: AdminLayoutProps) {
  const [session, pathname, returnTo, cookieStore] = await Promise.all([
    getCurrentSession(),
    getCurrentPathname(),
    getCurrentReturnTo(),
    cookies(),
  ]);
  const isDev = isDevEnvironment();
  const loginHref = loginPath(returnTo, isDev);
  const loginWithoutReturnHref = loginPath(undefined, isDev);

  if (session.status === "unauthenticated") {
    if (isLoginPath(pathname, isDev)) {
      return (
        <PublicStateShell>
          <NotFoundState loginHref={loginWithoutReturnHref} />
        </PublicStateShell>
      );
    }

    redirect(loginHref);
  }

  if (session.status !== "authenticated") {
    return (
      <SessionStateScreen
        state={session.status}
        loginHref={loginHref}
        logoutHref={loginWithoutReturnHref}
      />
    );
  }

  return (
    <SidebarProvider
      defaultOpen={sidebarDefaultOpen(cookieStore.get(SIDEBAR_COOKIE_NAME)?.value)}
      style={
        {
          "--sidebar-width": "var(--w-sidebar)",
          "--sidebar-width-icon": "calc(var(--target-min) + var(--sp-6))",
        } as CSSProperties
      }
    >
      <a
        href={`#${MAIN_CONTENT_ID}`}
        className="text-small text-primary-foreground bg-primary sr-only rounded-lg focus:not-sr-only focus:fixed focus:top-4 focus:left-4 focus:z-(--z-modal) focus:inline-flex focus:min-h-(--target-min) focus:items-center focus:px-4"
      >
        Pular para o conteúdo
      </a>
      <AppSidebar user={session.user} />
      <SidebarInset>
        <AppHeader
          userMenu={<UserMenu user={session.user} loginHref={loginWithoutReturnHref} />}
          selectedStudentSlot={
            session.user.role === GUARDIAN_ROLE ? <SelectedStudentHeader /> : undefined
          }
        />
        <main
          id={MAIN_CONTENT_ID}
          tabIndex={-1}
          className="flex flex-1 flex-col focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-inset focus-visible:outline-none"
        >
          <AppBreadcrumbs role={session.user.role} />
          <RouteAccessGate role={session.user.role} permissions={session.user.permissions}>
            {session.user.status === "AWAITING_FIRST_ACCESS" ? (
              <SessionStatePanel
                state="first-access-required"
                loginHref={loginHref}
                logoutHref={loginWithoutReturnHref}
              />
            ) : (
              children
            )}
          </RouteAccessGate>
        </main>
      </SidebarInset>
    </SidebarProvider>
  );
}
