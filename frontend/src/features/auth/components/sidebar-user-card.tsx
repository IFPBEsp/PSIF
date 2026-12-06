"use client";

import { LogoutButton } from "@/features/auth/components/logout-button";
import { initialsFromName, userDisplayRole } from "@/features/auth/lib/identity";
import type { AuthenticatedUser } from "@/features/auth/types/session";
import { Icon } from "@/shared/components/icon";

type SidebarUserCardProps = {
  user: AuthenticatedUser;
  loginHref: string;
};

export function SidebarUserCard({ user, loginHref }: SidebarUserCardProps) {
  return (
    <div className="bg-ink-100 flex items-center gap-3 rounded-xl p-3 group-data-[collapsible=icon]:justify-center group-data-[collapsible=icon]:bg-transparent group-data-[collapsible=icon]:p-0">
      <span
        aria-hidden="true"
        className="bg-sky-300 text-primary text-small flex size-(--sp-8) shrink-0 items-center justify-center rounded-full font-semibold"
      >
        {initialsFromName(user.name)}
      </span>
      <div className="flex min-w-0 flex-1 flex-col group-data-[collapsible=icon]:hidden">
        <span className="text-small text-primary truncate font-medium">{user.name}</span>
        <span className="text-caption text-ink-700 truncate">{userDisplayRole(user)}</span>
      </div>
      <LogoutButton
        loginHref={loginHref}
        variant="ghost"
        size="icon"
        aria-label="Sair"
        className="text-ink-700 min-h-(--target-min) min-w-(--target-min) rounded-full group-data-[collapsible=icon]:hidden"
      >
        <Icon name="psif-sair" size="md" />
      </LogoutButton>
    </div>
  );
}
