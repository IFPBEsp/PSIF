"use client";

import { useEffect, useRef, type ReactNode } from "react";

import { cn } from "@/shared/lib/cn";

type StateTitleProps = Readonly<{
  children: ReactNode;
  headingLevel?: 1 | 2;
  focusOnMount?: boolean;
  className?: string;
}>;

export function StateTitle({
  children,
  headingLevel = 2,
  focusOnMount = false,
  className,
}: StateTitleProps) {
  const ref = useRef<HTMLHeadingElement>(null);
  const Heading = headingLevel === 1 ? "h1" : "h2";

  useEffect(() => {
    if (focusOnMount) {
      ref.current?.focus();
    }
  }, [focusOnMount]);

  return (
    <Heading ref={ref} tabIndex={-1} className={cn("outline-none", className)}>
      {children}
    </Heading>
  );
}
