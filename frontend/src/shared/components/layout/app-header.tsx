"use client";

import type { ReactNode } from "react";

import { Icon } from "@/shared/components/icon";
import { NotificationBellSlot } from "@/shared/components/layout/notification-bell-slot";
import { Button } from "@/shared/components/ui/button";
import { useSidebar } from "@/shared/components/ui/sidebar";

export type AppHeaderProps = {
  userMenu: ReactNode;
  selectedStudentSlot?: ReactNode;
  notificationSlot?: ReactNode;
};

export function AppHeader({
  userMenu,
  selectedStudentSlot,
  notificationSlot = <NotificationBellSlot />,
}: AppHeaderProps) {
  const { openMobile, setOpenMobile } = useSidebar();

  return (
    <header className="bg-sidebar border-sidebar-border sticky top-0 z-(--z-sticky) flex h-[calc(var(--target-min)+var(--sp-5)+env(safe-area-inset-top))] w-full items-center gap-2 border-b px-(--page-pad) pt-[env(safe-area-inset-top)] md:px-8">
      <div className="flex min-w-0 flex-1 items-center">{selectedStudentSlot}</div>
      <div className="flex shrink-0 items-center gap-2">
        {notificationSlot}
        {userMenu}
        <Button
          type="button"
          variant="ghost"
          size="icon"
          onClick={() => setOpenMobile(true)}
          aria-label="Abrir menu"
          aria-expanded={openMobile}
          className="text-ink-900 min-h-(--target-min) min-w-(--target-min) rounded-full md:hidden"
        >
          <Icon name="psif-menu" size="lg" />
        </Button>
      </div>
    </header>
  );
}
