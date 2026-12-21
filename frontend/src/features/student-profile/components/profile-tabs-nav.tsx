"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";

import { PROFILE_TABS_LABEL } from "@/features/student-profile/constants/student-profile-messages";
import type { ProfileTabLink } from "@/features/student-profile/lib/profile-tabs";
import { cn } from "@/shared/lib/cn";

type ProfileTabsNavProps = Readonly<{
  tabs: readonly ProfileTabLink[];
}>;

export function ProfileTabsNav({ tabs }: ProfileTabsNavProps) {
  const pathname = usePathname();

  return (
    <nav aria-label={PROFILE_TABS_LABEL} className="overflow-x-auto">
      <ul className="flex gap-2">
        {tabs.map((tab) => {
          const current = pathname === tab.href;

          return (
            <li key={tab.href} className="shrink-0">
              <Link
                href={tab.href}
                aria-current={current ? "page" : undefined}
                className={cn(
                  "text-small text-primary flex min-h-(--target-min) items-center border-b-2 border-transparent px-3 font-semibold whitespace-nowrap focus-visible:-outline-offset-2",
                  current && "border-primary",
                )}
              >
                {tab.label}
              </Link>
            </li>
          );
        })}
      </ul>
    </nav>
  );
}
