"use client";

import { useEffect, useEffectEvent, useRef, useState, type ReactNode } from "react";
import { createPortal } from "react-dom";

import { institutionConfig } from "@/config/institution.config";
import { openPrintDialog } from "@/shared/lib/print/open-print-dialog";
import { waitForImages } from "@/shared/lib/print/wait-for-images";
import { formatDate } from "@/shared/utils/date";

type PrintDocumentProps = Readonly<{
  title: string;
  printedAt: string;
  confidential?: boolean;
  onOpened: () => void;
  onError: (error: unknown) => void;
  onDismiss: () => void;
  children: (imagesReady: boolean) => ReactNode;
}>;

export function PrintDocument({
  title,
  printedAt,
  confidential = false,
  onOpened,
  onError,
  onDismiss,
  children,
}: PrintDocumentProps) {
  const rootRef = useRef<HTMLDivElement>(null);
  const [imagesReady, setImagesReady] = useState<boolean | null>(null);
  const openDialog = useEffectEvent(() =>
    openPrintDialog(window, { onOpened, onError, onDismiss }),
  );

  useEffect(() => {
    let active = true;

    void waitForImages(rootRef.current?.querySelectorAll("img") ?? []).then((ready) => {
      if (active) {
        setImagesReady(ready);
      }
    });

    return () => {
      active = false;
    };
  }, []);

  useEffect(() => {
    if (imagesReady === null) {
      return;
    }

    return openDialog();
  }, [imagesReady]);

  return createPortal(
    <div ref={rootRef} data-print-root="">
      <header className="flex items-start justify-between gap-6 border-b border-border pb-4">
        <div>
          <p className="text-small font-semibold">{institutionConfig.campusName}</p>
          <p className="text-small text-ink-700">{institutionConfig.systemName}</p>
        </div>
        <div className="text-small text-right">
          <p>Impresso em {formatDate(printedAt)}</p>
          {confidential ? <p className="font-semibold">Documento confidencial</p> : null}
        </div>
      </header>
      <h1 className="text-h1 text-primary py-4 font-semibold">{title}</h1>
      {children(imagesReady !== false)}
    </div>,
    document.body,
  );
}
