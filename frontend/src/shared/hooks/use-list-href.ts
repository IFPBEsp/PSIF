"use client";

import { usePathname, useSearchParams } from "next/navigation";

import { buildReturnTo } from "@/shared/lib/api/return-to";

export function useListHref(): string {
  const pathname = usePathname();
  const searchParams = useSearchParams();

  return buildReturnTo(pathname, searchParams.toString());
}
