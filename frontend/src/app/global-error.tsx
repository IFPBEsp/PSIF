"use client";

import { useEffect } from "react";

import "@/app/globals.css";
import { figtree } from "@/app/fonts";
import { isPublicDevEnvironment } from "@/config/app.config";
import { loginPath } from "@/features/auth/lib/session-state-content";
import { ErrorState } from "@/shared/components/error-state";
import { IconSprite } from "@/shared/components/icon-sprite";
import { PublicStateShell } from "@/shared/components/layout/public-state-shell";
import {
  DARK_COLOR_SCHEME_QUERY,
  DARK_THEME_CLASS,
  THEME_STORAGE_KEY,
  isDarkTheme,
} from "@/shared/lib/theme";

type GlobalErrorProps = Readonly<{
  error: Error & { digest?: string };
  reset: () => void;
}>;

function readStoredTheme(): string | null {
  try {
    return window.localStorage.getItem(THEME_STORAGE_KEY);
  } catch {
    return null;
  }
}

export default function GlobalError({ error, reset }: GlobalErrorProps) {
  useEffect(() => {
    console.error(error);
  }, [error]);

  useEffect(() => {
    const dark = isDarkTheme(readStoredTheme(), window.matchMedia(DARK_COLOR_SCHEME_QUERY).matches);

    document.documentElement.classList.toggle(DARK_THEME_CLASS, dark);
  }, []);

  return (
    <html lang="pt-BR" className={figtree.variable}>
      <body>
        <IconSprite />
        <PublicStateShell>
          <ErrorState
            error={error}
            reset={reset}
            withRouter={false}
            loginHref={loginPath("/", isPublicDevEnvironment())}
          />
        </PublicStateShell>
      </body>
    </html>
  );
}
