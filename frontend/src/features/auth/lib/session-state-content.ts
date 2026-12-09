import { safeReturnTo } from "@/shared/lib/api/return-to";
import type { SessionState } from "@/shared/lib/api/session-state";
import { LOGIN_LABEL, systemStates } from "@/shared/lib/system-states";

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
        ...systemStates.accessDisabled,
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
        ...systemStates.sessionEnded,
        action: { label: LOGIN_LABEL, kind: "login" },
      };
  }
}

const LOGIN_PATH = "/login";
const DEV_LOGIN_PATH = "/dev-login";

function loginBasePath(isDev: boolean): string {
  return isDev ? DEV_LOGIN_PATH : LOGIN_PATH;
}

export function isLoginPath(path: string, isDev: boolean): boolean {
  const [pathname = ""] = path.split(/[?#]/);

  return pathname.replace(/\/+$/, "") === loginBasePath(isDev);
}

export function loginPath(returnTo: string | undefined, isDev: boolean): string {
  const base = loginBasePath(isDev);

  const target = safeReturnTo(returnTo);

  if (!target) {
    return base;
  }

  return `${base}?next=${encodeURIComponent(target)}`;
}
