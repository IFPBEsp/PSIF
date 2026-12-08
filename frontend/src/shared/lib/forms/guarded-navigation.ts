type ClickLike = Pick<
  MouseEvent,
  "defaultPrevented" | "button" | "metaKey" | "ctrlKey" | "shiftKey" | "altKey" | "target"
>;

type LocationLike = Pick<Location, "origin" | "pathname" | "search">;

export function isGuardedNavigation(event: ClickLike, location: LocationLike): string | null {
  if (
    event.defaultPrevented ||
    event.button !== 0 ||
    event.metaKey ||
    event.ctrlKey ||
    event.shiftKey ||
    event.altKey
  ) {
    return null;
  }

  const anchor = findAnchor(event.target);

  if (!anchor || anchor.hasAttribute("download")) {
    return null;
  }

  const target = anchor.getAttribute("target");

  if (target && target !== "_self") {
    return null;
  }

  const rawHref = anchor.getAttribute("href");

  if (!rawHref || rawHref.startsWith("#")) {
    return null;
  }

  const url = new URL(rawHref, `${location.origin}${location.pathname}${location.search}`);

  if (url.origin !== location.origin) {
    return null;
  }

  if (url.pathname === location.pathname && url.search === location.search) {
    return null;
  }

  return `${url.pathname}${url.search}${url.hash}`;
}

function findAnchor(target: EventTarget | null): Element | null {
  if (!target || typeof (target as Element).closest !== "function") {
    return null;
  }

  return (target as Element).closest("a[href]");
}
