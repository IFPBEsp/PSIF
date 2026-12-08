import "server-only";

export type SessionTokens = {
  accessToken: string;
  refreshToken?: string;
  expiresInSeconds?: number;
  refreshExpiresInSeconds?: number;
};

export type SessionCookieOptions = {
  httpOnly: true;
  secure: boolean;
  sameSite: "lax";
  path: "/";
  maxAge: number;
};

export type SessionCookie = {
  name: string;
  value: string;
  options: SessionCookieOptions;
};

export type CookieReader = {
  get(name: string): { value: string } | undefined;
};

export type BackendSession = {
  accessToken?: string;
  refreshToken?: string;
  expiresInSeconds?: number;
  refreshExpiresInSeconds?: number;
};

const DEFAULT_ACCESS_COOKIE_NAME = "psif_access_token";
const DEFAULT_REFRESH_COOKIE_NAME = "psif_refresh_token";
const DEFAULT_SESSION_HINT_COOKIE_NAME = "psif_session_hint";
const SESSION_HINT_VALUE = "1";
const SESSION_HINT_MAX_AGE_SECONDS = 30 * 24 * 60 * 60;

const ACCESS_TOKEN_MAX_AGE_SECONDS = 10 * 60;
export const REFRESH_TOKEN_MAX_AGE_SECONDS = 2 * 60 * 60;

export function accessCookieName(): string {
  return process.env.AUTH_ACCESS_COOKIE_NAME?.trim() || DEFAULT_ACCESS_COOKIE_NAME;
}

export function refreshCookieName(): string {
  return process.env.AUTH_REFRESH_COOKIE_NAME?.trim() || DEFAULT_REFRESH_COOKIE_NAME;
}

export function sessionHintCookieName(): string {
  return process.env.AUTH_SESSION_HINT_COOKIE_NAME?.trim() || DEFAULT_SESSION_HINT_COOKIE_NAME;
}

export function hadSession(cookies: CookieReader): boolean {
  return cookies.get(sessionHintCookieName())?.value === SESSION_HINT_VALUE;
}

export function clearedSessionHintCookie(): SessionCookie {
  return {
    name: sessionHintCookieName(),
    value: "",
    options: { ...baseCookieOptions(), maxAge: 0 },
  };
}

export function readSessionTokens(cookies: CookieReader): {
  accessToken?: string;
  refreshToken?: string;
} {
  return {
    accessToken: cookies.get(accessCookieName())?.value || undefined,
    refreshToken: cookies.get(refreshCookieName())?.value || undefined,
  };
}

export function toSessionTokens(response: BackendSession): SessionTokens {
  if (!response.accessToken) {
    throw new Error("O backend não devolveu os tokens da sessão.");
  }

  const tokens: SessionTokens = { accessToken: response.accessToken };

  if (response.refreshToken) {
    tokens.refreshToken = response.refreshToken;
  }

  if (isPositiveSeconds(response.expiresInSeconds)) {
    tokens.expiresInSeconds = response.expiresInSeconds;
  }

  if (isPositiveSeconds(response.refreshExpiresInSeconds)) {
    tokens.refreshExpiresInSeconds = response.refreshExpiresInSeconds;
  }

  return tokens;
}

export function sessionCookies(tokens: SessionTokens): SessionCookie[] {
  const cookies: SessionCookie[] = [
    {
      name: accessCookieName(),
      value: tokens.accessToken,
      options: {
        ...baseCookieOptions(),
        maxAge: tokens.expiresInSeconds ?? ACCESS_TOKEN_MAX_AGE_SECONDS,
      },
    },
  ];

  if (tokens.refreshToken) {
    cookies.push({
      name: refreshCookieName(),
      value: tokens.refreshToken,
      options: {
        ...baseCookieOptions(),
        maxAge: tokens.refreshExpiresInSeconds ?? REFRESH_TOKEN_MAX_AGE_SECONDS,
      },
    });
  }

  cookies.push({
    name: sessionHintCookieName(),
    value: SESSION_HINT_VALUE,
    options: { ...baseCookieOptions(), maxAge: SESSION_HINT_MAX_AGE_SECONDS },
  });

  return cookies;
}

export function clearedSessionCookies(): SessionCookie[] {
  return [
    { name: accessCookieName(), value: "", options: { ...baseCookieOptions(), maxAge: 0 } },
    { name: refreshCookieName(), value: "", options: { ...baseCookieOptions(), maxAge: 0 } },
  ];
}

export function baseCookieOptions(): Omit<SessionCookieOptions, "maxAge"> {
  return {
    httpOnly: true,
    secure: process.env.NODE_ENV === "production",
    sameSite: "lax",
    path: "/",
  };
}

function isPositiveSeconds(value: unknown): value is number {
  return typeof value === "number" && Number.isFinite(value) && value > 0;
}
