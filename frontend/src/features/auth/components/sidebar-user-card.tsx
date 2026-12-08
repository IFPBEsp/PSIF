import { UserAvatar } from "@/features/auth/components/user-avatar";
import { userDisplayRole } from "@/features/auth/lib/identity";
import type { AuthenticatedUser } from "@/features/auth/types/session";

type SidebarUserCardProps = {
  user: Pick<AuthenticatedUser, "name" | "role" | "jobTitle">;
};

export function SidebarUserCard({ user }: SidebarUserCardProps) {
  return (
    <div className="bg-ink-100 flex items-center gap-3 rounded-xl p-3 group-data-[collapsible=icon]:justify-center group-data-[collapsible=icon]:bg-transparent group-data-[collapsible=icon]:p-0">
      <UserAvatar name={user.name} />
      <div className="flex min-w-0 flex-1 flex-col group-data-[collapsible=icon]:hidden">
        <span className="text-small text-primary truncate font-medium">{user.name}</span>
        <span className="text-caption text-ink-700 truncate">{userDisplayRole(user)}</span>
      </div>
    </div>
  );
}
