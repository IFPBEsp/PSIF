import "server-only";

export type SessionTokens = {
  accessToken: string;
  refreshToken: string;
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

const DEFAULT_ACCESS_COOKIE_NAME = "psif_access_token";
const DEFAULT_REFRESH_COOKIE_NAME = "psif_refresh_token";

const ACCESS_TOKEN_MAX_AGE_SECONDS = 10 * 60;
const REFRESH_TOKEN_MAX_AGE_SECONDS = 2 * 60 * 60;

export function accessCookieName(): string {
  return process.env.AUTH_ACCESS_COOKIE_NAME?.trim() || DEFAULT_ACCESS_COOKIE_NAME;
}

export function refreshCookieName(): string {
  return process.env.AUTH_REFRESH_COOKIE_NAME?.trim() || DEFAULT_REFRESH_COOKIE_NAME;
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

export function toSessionTokens(response: {
  accessToken?: string;
  refreshToken?: string;
}): SessionTokens {
  if (!response.accessToken || !response.refreshToken) {
    throw new Error("O backend não devolveu os tokens da sessão.");
  }

  return {
    accessToken: response.accessToken,
    refreshToken: response.refreshToken,
  };
}

export function sessionCookies(tokens: SessionTokens): SessionCookie[] {
  return [
    {
      name: accessCookieName(),
      value: tokens.accessToken,
      options: { ...baseCookieOptions(), maxAge: ACCESS_TOKEN_MAX_AGE_SECONDS },
    },
    {
      name: refreshCookieName(),
      value: tokens.refreshToken,
      options: { ...baseCookieOptions(), maxAge: REFRESH_TOKEN_MAX_AGE_SECONDS },
    },
  ];
}

export function clearedSessionCookies(): SessionCookie[] {
  return [
    { name: accessCookieName(), value: "", options: { ...baseCookieOptions(), maxAge: 0 } },
    { name: refreshCookieName(), value: "", options: { ...baseCookieOptions(), maxAge: 0 } },
  ];
}

function baseCookieOptions(): Omit<SessionCookieOptions, "maxAge"> {
  return {
    httpOnly: true,
    secure: process.env.NODE_ENV === "production",
    sameSite: "lax",
    path: "/",
  };
}
