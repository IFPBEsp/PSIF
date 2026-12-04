"use client";

import { useRouter } from "next/navigation";
import { useState, type ComponentProps } from "react";

import { Button } from "@/shared/components/ui/button";

type LogoutButtonProps = Omit<ComponentProps<typeof Button>, "onClick" | "type"> & {
  loginHref: string;
};

export function LogoutButton({ loginHref, children, ...props }: LogoutButtonProps) {
  const router = useRouter();
  const [pending, setPending] = useState(false);

  async function handleLogout() {
    setPending(true);

    try {
      await fetch("/api/auth/logout", { method: "POST" });
    } finally {
      router.replace(loginHref);
      router.refresh();
    }
  }

  return (
    <Button type="button" onClick={handleLogout} disabled={pending} {...props}>
      {children ?? "Sair"}
    </Button>
  );
}
