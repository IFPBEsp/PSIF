"use client";

import { useEffect } from "react";

export function EndSessionOnMount() {
  useEffect(() => {
    void fetch("/api/auth/logout", { method: "POST" }).catch(() => undefined);
  }, []);

  return null;
}
