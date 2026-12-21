"use client";

import Image from "next/image";
import { useState } from "react";

import { cn } from "@/shared/lib/cn";
import { initialsFromName } from "@/shared/utils/initials";

const sizes = {
  xs: { box: "size-(--sp-8)", text: "text-caption", pixels: 32 },
  sm: { box: "size-(--target-min)", text: "text-small", pixels: 44 },
  md: { box: "size-(--avatar-sm)", text: "text-h2", pixels: 56 },
  lg: { box: "size-(--avatar-md)", text: "text-h2", pixels: 80 },
} as const;

export type AvatarSize = keyof typeof sizes;

type AvatarProps = Readonly<{
  name: string;
  photoUrl?: string | null;
  size?: AvatarSize;
  decorative?: boolean;
  eager?: boolean;
  className?: string;
}>;

export function Avatar({
  name,
  photoUrl,
  size = "xs",
  decorative = false,
  eager = false,
  className,
}: AvatarProps) {
  const [failedUrl, setFailedUrl] = useState<string | null>(null);
  const { box, text, pixels } = sizes[size];
  const showPhoto = Boolean(photoUrl) && photoUrl !== failedUrl;
  const frame = cn("flex shrink-0 overflow-hidden rounded-full", box, className);

  if (showPhoto && photoUrl) {
    return (
      <Image
        src={photoUrl}
        alt={decorative ? "" : name}
        width={pixels}
        height={pixels}
        unoptimized
        loading={eager ? "eager" : "lazy"}
        onError={() => setFailedUrl(photoUrl)}
        className={cn(frame, "object-cover")}
      />
    );
  }

  return (
    <span
      role={decorative ? undefined : "img"}
      aria-label={decorative ? undefined : name}
      aria-hidden={decorative ? true : undefined}
      className={cn(
        frame,
        text,
        "text-primary items-center justify-center bg-sky-300 font-semibold",
      )}
    >
      {initialsFromName(name)}
    </span>
  );
}
