import type { Metadata, Viewport } from "next";
import type { ReactNode } from "react";

import "@/app/globals.css";
import { figtree } from "@/app/fonts";
import { IconSprite } from "@/shared/components/icon-sprite";
import { AppProviders } from "@/shared/components/providers/app-providers";
import { ThemeProvider } from "@/shared/components/theme-provider";
import { THEME_STORAGE_KEY } from "@/shared/lib/theme";

export const metadata: Metadata = {
  title: "PSIF",
};

export const viewport: Viewport = {
  viewportFit: "cover",
};

type RootLayoutProps = Readonly<{
  children: ReactNode;
}>;

export default function RootLayout({ children }: RootLayoutProps) {
  return (
    <html lang="pt-BR" className={figtree.variable} suppressHydrationWarning>
      <body>
        <IconSprite />
        <ThemeProvider
          attribute="class"
          defaultTheme="system"
          storageKey={THEME_STORAGE_KEY}
          enableSystem
          disableTransitionOnChange
        >
          <AppProviders>{children}</AppProviders>
        </ThemeProvider>
      </body>
    </html>
  );
}
