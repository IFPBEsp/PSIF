import { notFound } from "next/navigation";

import { isDevEnvironment } from "@/config/app.config";
import { listDevUsers } from "@/features/auth/api/dev-users";
import { DevLoginForm } from "@/features/auth/components/dev-login-form";
import { PublicStateShell } from "@/shared/components/layout/public-state-shell";

export const dynamic = "force-dynamic";

type DevLoginPageProps = {
  searchParams: Promise<{ next?: string }>;
};

export default async function DevLoginPage({ searchParams }: DevLoginPageProps) {
  if (!isDevEnvironment()) {
    notFound();
  }

  const [users, { next }] = await Promise.all([listDevUsers(), searchParams]);

  return (
    <PublicStateShell>
      <div className="mb-8 flex flex-col items-center gap-2 text-center">
        <h1 className="text-h2 text-ink-900 font-semibold">Entrar em desenvolvimento</h1>
        <p className="text-body text-ink-700">
          Escolha uma conta do seed para acessar a aplicação.
        </p>
      </div>
      <DevLoginForm users={users} next={next} />
    </PublicStateShell>
  );
}
