import type { SessionState } from "@/shared/lib/api/session-state";

export type SessionStateContent = {
  title: string;
  message: string;
  action: {
    label: string;
    kind: "login" | "logout";
  };
};

export function sessionStateContent(state: SessionState): SessionStateContent {
  switch (state) {
    case "access-disabled":
      return {
        title: "Acesso desativado",
        message: "Seu acesso foi desativado. Procure a psicopedagoga.",
        action: { label: "Sair", kind: "logout" },
      };
    case "first-access-required":
      return {
        title: "Primeiro acesso pendente",
        message: "Conclua seu primeiro acesso para continuar.",
        action: { label: "Sair", kind: "logout" },
      };
    case "session-ended":
      return {
        title: "Sessão encerrada",
        message: "Sua sessão foi encerrada. Entre de novo para continuar.",
        action: { label: "Entrar", kind: "login" },
      };
  }
}

export function loginPath(returnTo: string | undefined, isDev: boolean): string {
  const base = isDev ? "/dev-login" : "/login";

  if (!returnTo || returnTo === "/" || !returnTo.startsWith("/")) {
    return base;
  }

  return `${base}?next=${encodeURIComponent(returnTo)}`;
}
