"use client";

import { useRouter } from "next/navigation";
import { useState } from "react";

import type { DevUserResponse } from "@/generated/api/schemas";
import { Button } from "@/shared/components/ui/button";
import { safeReturnTo } from "@/shared/lib/api/return-to";

type DevLoginFormProps = {
  users: DevUserResponse[];
  next?: string;
};

export function DevLoginForm({ users, next }: DevLoginFormProps) {
  const router = useRouter();
  const returnTo = safeReturnTo(next) ?? undefined;
  const [pendingId, setPendingId] = useState<string>();
  const [error, setError] = useState<string>();

  async function handleLogin(userId: string) {
    setPendingId(userId);
    setError(undefined);

    try {
      const response = await fetch("/api/auth/dev-login", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ userId, next: returnTo }),
      });

      if (!response.ok) {
        const problem = (await response.json().catch(() => null)) as { detail?: string } | null;
        setError(problem?.detail ?? "Não foi possível entrar. Tente de novo.");
        return;
      }

      router.replace(returnTo ?? "/");
      router.refresh();
    } catch {
      setError("Não foi possível entrar. Tente de novo.");
    } finally {
      setPendingId(undefined);
    }
  }

  return (
    <div className="mx-auto flex w-full max-w-md flex-col gap-4">
      {error ? (
        <p role="alert" className="text-body text-destructive">
          {error}
        </p>
      ) : null}
      <ul className="flex flex-col gap-2">
        {users.map((user) => (
          <li key={user.id}>
            <Button
              type="button"
              variant="outline"
              className="h-auto w-full flex-col items-start gap-0.5 py-3 text-left"
              disabled={pendingId !== undefined}
              onClick={() => user.id && handleLogin(user.id)}
            >
              <span className="text-body text-ink-900 font-medium">{user.name}</span>
              <span className="text-caption text-ink-700">
                {user.email} · {user.role}
              </span>
            </Button>
          </li>
        ))}
      </ul>
      {users.length === 0 ? (
        <p className="text-body text-ink-700">Nenhuma conta de desenvolvimento encontrada.</p>
      ) : null}
    </div>
  );
}
