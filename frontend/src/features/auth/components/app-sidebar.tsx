"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";

import { isNavigationItemActive, menuFor, type NavigationIcon } from "@/config/navigation.config";
import { SidebarUserCard } from "@/features/auth/components/sidebar-user-card";
import type { AuthenticatedUser } from "@/features/auth/types/session";
import { Icon, type IconName } from "@/shared/components/icon";
import { SidebarCollapseButton } from "@/shared/components/layout/sidebar-collapse-button";
import { SidebarSearch } from "@/shared/components/layout/sidebar-search";
import {
  Sidebar,
  SidebarContent,
  SidebarFooter,
  SidebarGroup,
  SidebarGroupContent,
  SidebarHeader,
  SidebarMenu,
  SidebarMenuButton,
  SidebarMenuItem,
  useSidebar,
} from "@/shared/components/ui/sidebar";

type AppSidebarProps = {
  user: AuthenticatedUser;
};

function NavigationItemIcon({
  icon,
  activeIcon,
  active,
}: {
  icon: NavigationIcon;
  activeIcon?: IconName;
  active: boolean;
}) {
  if (typeof icon === "string") {
    return (
      <Icon name={active && activeIcon ? activeIcon : icon} size="lg" className="size-(--ic-lg)!" />
    );
  }

  const LucideIcon = icon;

  return (
    <LucideIcon
      aria-hidden="true"
      focusable="false"
      strokeWidth={active ? 2.25 : 1.75}
      className="size-(--ic-lg)! shrink-0"
    />
  );
}

export function AppSidebar({ user }: AppSidebarProps) {
  const pathname = usePathname();
  const { setOpenMobile } = useSidebar();
  const items = menuFor(user);

  return (
    <Sidebar collapsible="icon" className="group-data-[side=left]:border-r-0">
      <SidebarHeader className="border-sidebar-border h-[calc(var(--target-min)+var(--sp-5)+env(safe-area-inset-top))] shrink-0 justify-center border-b px-6 py-0 pt-[env(safe-area-inset-top)] group-data-[collapsible=icon]:px-2">
        <div className="flex items-center justify-between group-data-[collapsible=icon]:justify-center">
          <span className="text-h1 text-primary font-semibold group-data-[collapsible=icon]:hidden">
            PSIF
          </span>
          <SidebarCollapseButton />
        </div>
      </SidebarHeader>
      <SidebarSearch />
      <SidebarContent>
        <nav aria-label="Principal">
          <SidebarGroup className="px-3 py-2">
            <SidebarGroupContent>
              <SidebarMenu className="gap-0.5">
                {items.map((item) => {
                  const active = isNavigationItemActive(pathname, item.href);

                  return (
                    <SidebarMenuItem key={item.id}>
                      <SidebarMenuButton
                        asChild
                        isActive={active}
                        tooltip={item.label}
                        className="text-body text-ink-700 hover:text-ink-700 data-[active=true]:text-primary data-[active=true]:hover:text-primary h-auto min-h-(--target-min) gap-2.5 rounded-lg px-3 font-medium group-data-[collapsible=icon]:mx-auto group-data-[collapsible=icon]:size-(--target-min)! group-data-[collapsible=icon]:justify-center group-data-[collapsible=icon]:gap-0 group-data-[collapsible=icon]:px-0! data-[active=true]:bg-sky-100 data-[active=true]:font-semibold data-[active=true]:hover:bg-sky-100"
                      >
                        <Link
                          href={item.href}
                          onClick={() => setOpenMobile(false)}
                          aria-current={active ? "page" : undefined}
                        >
                          <NavigationItemIcon
                            icon={item.icon}
                            activeIcon={item.activeIcon}
                            active={active}
                          />
                          <span className="group-data-[collapsible=icon]:sr-only">
                            {item.label}
                          </span>
                        </Link>
                      </SidebarMenuButton>
                    </SidebarMenuItem>
                  );
                })}
              </SidebarMenu>
            </SidebarGroupContent>
          </SidebarGroup>
        </nav>
      </SidebarContent>
      <SidebarFooter className="p-3">
        <SidebarUserCard user={user} />
      </SidebarFooter>
    </Sidebar>
  );
}
