"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useSyncExternalStore, useTransition } from "react";

import { EmptyState } from "@/shared/components/empty-state";
import { Button } from "@/shared/components/ui/button";
import { isOfflineFailure } from "@/shared/lib/forms/submit-error-message";
import { HOME_LABEL, LOGIN_LABEL, RETRY_LABEL, systemStates } from "@/shared/lib/system-states";

type ErrorStateProps = Readonly<{
  error: Error;
  reset: () => void;
  withRouter?: boolean;
  loginHref?: string;
  className?: string;
}>;

export function ErrorState(props: ErrorStateProps) {
  return props.withRouter === false ? (
    <ErrorStateView {...props} />
  ) : (
    <RoutedErrorState {...props} />
  );
}

function RoutedErrorState(props: ErrorStateProps) {
  const router = useRouter();
  const [pending, startTransition] = useTransition();

  return (
    <ErrorStateView
      {...props}
      pending={pending}
      onRetry={() => {
        startTransition(() => {
          router.refresh();
          props.reset();
        });
      }}
    />
  );
}

type ErrorStateViewProps = ErrorStateProps & {
  pending?: boolean;
  onRetry?: () => void;
};

function ErrorStateView({
  error,
  reset,
  withRouter = true,
  loginHref,
  pending = false,
  onRetry,
  className,
}: ErrorStateViewProps) {
  const online = useSyncExternalStore(subscribeToConnection, getOnline, getServerOnline);
  const offline = isOfflineFailure(error, online);
  const content = offline ? systemStates.offline : systemStates.unexpected;

  return (
    <EmptyState
      headingLevel={1}
      focusTitle
      icon="psif-alerta"
      title={content.title}
      description={content.message}
      className={className}
      action={
        <>
          <Button type="button" disabled={pending} onClick={onRetry ?? reset}>
            {RETRY_LABEL}
          </Button>
          {offline ? null : (
            <Button asChild variant="outline">
              {withRouter ? (
                <Link href="/">{HOME_LABEL}</Link>
              ) : (
                // eslint-disable-next-line @next/next/no-html-link-for-pages
                <a href="/">{HOME_LABEL}</a>
              )}
            </Button>
          )}
          {offline || !loginHref ? null : (
            <Button asChild variant="outline">
              {withRouter ? (
                <Link href={loginHref}>{LOGIN_LABEL}</Link>
              ) : (
                <a href={loginHref}>{LOGIN_LABEL}</a>
              )}
            </Button>
          )}
        </>
      }
    />
  );
}

function subscribeToConnection(onChange: () => void): () => void {
  window.addEventListener("online", onChange);
  window.addEventListener("offline", onChange);

  return () => {
    window.removeEventListener("online", onChange);
    window.removeEventListener("offline", onChange);
  };
}

function getOnline(): boolean {
  return navigator.onLine;
}

function getServerOnline(): boolean {
  return true;
}
