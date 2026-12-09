import { Avatar } from "@/shared/components/avatar";

type UserAvatarProps = {
  name: string;
  className?: string;
};

export function UserAvatar({ name, className }: UserAvatarProps) {
  return <Avatar name={name} decorative className={className} />;
}
