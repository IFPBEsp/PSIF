"use client";

import { useRouter } from "next/navigation";
import { useState, type ComponentProps } from "react";

import { Button } from "@/shared/components/ui/button";

type LogoutButtonProps = Omit<ComponentProps<typeof Button>, "onClick" | "type"> & {
  loginHref: string;
};

export function useLogout(loginHref: string) {
  const router = useRouter();
  const [pending, setPending] = useState(false);

  async function logout() {
    setPending(true);

    try {
      await fetch("/api/auth/logout", { method: "POST" });
    } finally {
      router.replace(loginHref);
      router.refresh();
    }
  }

  return { logout, pending };
}

export function LogoutButton({ loginHref, children, ...props }: LogoutButtonProps) {
  const { logout, pending } = useLogout(loginHref);

  return (
    <Button type="button" onClick={logout} disabled={pending} {...props}>
      {children ?? "Sair"}
    </Button>
  );
}
