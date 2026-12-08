"use client";

import type { ComponentProps, ReactNode } from "react";

import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/shared/components/ui/dialog";
import {
  Drawer,
  DrawerContent,
  DrawerDescription,
  DrawerFooter,
  DrawerHeader,
  DrawerTitle,
} from "@/shared/components/ui/drawer";
import { useIsMobile } from "@/shared/hooks/use-mobile";
import { useReturnFocus } from "@/shared/hooks/use-return-focus";

type AutoFocusHandler = ComponentProps<typeof DialogContent>["onOpenAutoFocus"];

type ResponsiveDialogProps = Readonly<{
  open: boolean;
  onOpenChange: (open: boolean) => void;
  title: string;
  description?: ReactNode;
  children?: ReactNode;
  footer?: ReactNode;
  role?: "dialog" | "alertdialog";
  onOpenAutoFocus?: AutoFocusHandler;
  dismissible?: boolean;
}>;

export function ResponsiveDialog({
  open,
  onOpenChange,
  title,
  description,
  children,
  footer,
  role = "dialog",
  onOpenAutoFocus,
  dismissible = true,
}: ResponsiveDialogProps) {
  const isMobile = useIsMobile();
  const { rememberFocus, restoreFocus } = useReturnFocus();

  const handleOpenAutoFocus: AutoFocusHandler = (event) => {
    rememberFocus();
    onOpenAutoFocus?.(event);
  };

  function handleOpenChange(next: boolean) {
    if (!next && !dismissible) {
      return;
    }

    onOpenChange(next);
  }

  if (isMobile) {
    return (
      <Drawer open={open} onOpenChange={handleOpenChange} dismissible={dismissible} autoFocus>
        <DrawerContent
          role={role}
          onOpenAutoFocus={handleOpenAutoFocus}
          onCloseAutoFocus={restoreFocus}
        >
          <DrawerHeader>
            <DrawerTitle>{title}</DrawerTitle>
            {description ? <DrawerDescription>{description}</DrawerDescription> : null}
          </DrawerHeader>
          {children ? <div className="px-4">{children}</div> : null}
          {footer ? (
            <DrawerFooter className="pb-[max(var(--sp-4),env(safe-area-inset-bottom))]">
              {footer}
            </DrawerFooter>
          ) : null}
        </DrawerContent>
      </Drawer>
    );
  }

  return (
    <Dialog open={open} onOpenChange={handleOpenChange}>
      <DialogContent
        role={role}
        onOpenAutoFocus={handleOpenAutoFocus}
        onCloseAutoFocus={restoreFocus}
        showCloseButton={dismissible}
        onInteractOutside={dismissible ? undefined : (event) => event.preventDefault()}
        onEscapeKeyDown={dismissible ? undefined : (event) => event.preventDefault()}
      >
        <DialogHeader>
          <DialogTitle>{title}</DialogTitle>
          {description ? <DialogDescription>{description}</DialogDescription> : null}
        </DialogHeader>
        {children}
        {footer ? <DialogFooter>{footer}</DialogFooter> : null}
      </DialogContent>
    </Dialog>
  );
}
