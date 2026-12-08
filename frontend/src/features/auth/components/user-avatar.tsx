import { initialsFromName } from "@/features/auth/lib/identity";
import { cn } from "@/shared/lib/cn";

type UserAvatarProps = {
  name: string;
  className?: string;
};

export function UserAvatar({ name, className }: UserAvatarProps) {
  return (
    <span
      aria-hidden="true"
      className={cn(
        "bg-sky-300 text-primary text-caption flex size-(--sp-8) shrink-0 items-center justify-center rounded-full font-semibold",
        className,
      )}
    >
      {initialsFromName(name)}
    </span>
  );
}
