"use client";

import Link from "next/link";
import { useTheme } from "next-themes";
import { useState, type ComponentProps } from "react";

import { availableUserMenuItems } from "@/config/navigation.config";
import { UserAvatar } from "@/features/auth/components/user-avatar";
import { useLogout } from "@/features/auth/components/logout-button";
import { userDisplayRole } from "@/features/auth/lib/identity";
import type { AuthenticatedUser } from "@/features/auth/types/session";
import { Icon } from "@/shared/components/icon";
import { ResponsiveDialog } from "@/shared/components/responsive-dialog";
import { APPEARANCE_LABEL, ThemeSelector, themeOptions } from "@/shared/components/theme-selector";
import { Button } from "@/shared/components/ui/button";
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuLabel,
  DropdownMenuRadioGroup,
  DropdownMenuRadioItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from "@/shared/components/ui/dropdown-menu";
import { useFinePointer } from "@/shared/hooks/use-fine-pointer";

const accountItems = availableUserMenuItems();
const MENU_LABEL = "Menu do usuário";

type MenuUser = Pick<AuthenticatedUser, "name" | "role" | "jobTitle">;

type UserMenuProps = {
  user: MenuUser;
  loginHref: string;
};

export function UserMenu({ user, loginHref }: UserMenuProps) {
  const finePointer = useFinePointer();

  return finePointer ? (
    <UserDropdownMenu user={user} loginHref={loginHref} />
  ) : (
    <UserMenuSheet user={user} loginHref={loginHref} />
  );
}

function UserDropdownMenu({ user, loginHref }: UserMenuProps) {
  const { logout, pending } = useLogout(loginHref);
  const { theme, setTheme } = useTheme();

  return (
    <DropdownMenu>
      <DropdownMenuTrigger asChild>
        <UserMenuTrigger user={user} />
      </DropdownMenuTrigger>
      <DropdownMenuContent>
        <DropdownMenuLabel>
          <span className="text-primary truncate font-semibold">{user.name}</span>
          <span className="text-caption text-ink-700 truncate font-normal">
            {userDisplayRole(user)}
          </span>
        </DropdownMenuLabel>
        <DropdownMenuSeparator />
        {accountItems.length > 0 ? (
          <>
            {accountItems.map((item) => (
              <DropdownMenuItem key={item.id} asChild>
                <Link href={item.href}>
                  <Icon name={item.icon} size="md" className="text-ink-700" />
                  {item.label}
                </Link>
              </DropdownMenuItem>
            ))}
            <DropdownMenuSeparator />
          </>
        ) : null}
        <DropdownMenuLabel className="text-caption text-primary font-semibold">
          {APPEARANCE_LABEL}
        </DropdownMenuLabel>
        <DropdownMenuRadioGroup
          aria-label={APPEARANCE_LABEL}
          value={theme}
          onValueChange={setTheme}
        >
          {themeOptions.map((option) => (
            <DropdownMenuRadioItem key={option.value} value={option.value}>
              {option.label}
            </DropdownMenuRadioItem>
          ))}
        </DropdownMenuRadioGroup>
        <DropdownMenuSeparator />
        <DropdownMenuItem
          disabled={pending}
          onSelect={() => {
            void logout();
          }}
        >
          <Icon name="psif-sair" size="md" className="text-ink-700" />
          Sair
        </DropdownMenuItem>
      </DropdownMenuContent>
    </DropdownMenu>
  );
}

function UserMenuSheet({ user, loginHref }: UserMenuProps) {
  const { logout, pending } = useLogout(loginHref);
  const [open, setOpen] = useState(false);

  return (
    <>
      <UserMenuTrigger
        user={user}
        aria-haspopup="dialog"
        aria-expanded={open}
        onClick={() => setOpen(true)}
      />
      <ResponsiveDialog
        open={open}
        onOpenChange={setOpen}
        title={user.name}
        description={userDisplayRole(user)}
      >
        <div className="flex flex-col gap-4 pb-[max(var(--sp-4),env(safe-area-inset-bottom))]">
          {accountItems.map((item) => (
            <Button
              key={item.id}
              asChild
              variant="ghost"
              className="text-body text-ink-900 justify-start px-3"
            >
              <Link href={item.href} onClick={() => setOpen(false)}>
                <Icon name={item.icon} size="md" className="text-ink-700" />
                {item.label}
              </Link>
            </Button>
          ))}
          <div className="px-3">
            <ThemeSelector />
          </div>
          <Button
            type="button"
            variant="ghost"
            disabled={pending}
            onClick={() => {
              void logout();
            }}
            className="text-body text-ink-900 justify-start px-3"
          >
            <Icon name="psif-sair" size="md" className="text-ink-700" />
            Sair
          </Button>
        </div>
      </ResponsiveDialog>
    </>
  );
}

type UserMenuTriggerProps = ComponentProps<typeof Button> & {
  user: MenuUser;
};

function UserMenuTrigger({ user, ...props }: UserMenuTriggerProps) {
  return (
    <Button
      type="button"
      variant="ghost"
      className="text-ink-900 min-h-(--target-min) min-w-0 gap-2 rounded-full px-1.5 sm:pr-3"
      {...props}
    >
      <UserAvatar name={user.name} />
      <span className="sr-only">{MENU_LABEL}: </span>
      <span className="text-small hidden truncate font-medium sm:inline">{user.name}</span>
      <span className="sr-only sm:hidden">{user.name}</span>
      <Icon name="psif-abrir-lista" size="sm" className="text-ink-700 hidden sm:block" />
    </Button>
  );
}
