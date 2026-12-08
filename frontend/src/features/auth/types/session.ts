import type { UserIdentityResponse } from "@/generated/api/schemas";

export type AuthenticatedUser = {
  id: string;
  name: string;
  email: string;
  role: string;
  jobTitle?: string;
  status: string;
  permissions: string[];
};

export type CurrentSession =
  | { status: "authenticated"; user: AuthenticatedUser }
  | { status: "unauthenticated" }
  | { status: "session-ended" }
  | { status: "access-disabled" };

export function toAuthenticatedUser(identity: UserIdentityResponse): AuthenticatedUser {
  return {
    id: identity.id ?? "",
    name: identity.name ?? "",
    email: identity.email ?? "",
    role: identity.role ?? "",
    jobTitle: identity.jobTitle,
    status: identity.status ?? "",
    permissions: identity.permissions ?? [],
  };
}
