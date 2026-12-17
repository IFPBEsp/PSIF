import {
  dynamicSegmentLabel,
  navigationItems,
  segmentLabels,
  type NavigationItem,
} from "@/config/navigation.config";

export type Breadcrumb = {
  label: string;
  href?: string;
};

export function buildBreadcrumbs(
  pathname: string,
  role: string,
  items: readonly NavigationItem[] = navigationItems,
): Breadcrumb[] {
  const [first, ...rest] = pathname.split("/").filter(Boolean);
  const section = items.find(
    (item) =>
      item.href !== "/" &&
      item.href === `/${first}` &&
      item.roles.some((itemRole) => itemRole === role),
  );

  if (!section) {
    return [];
  }

  const trail: Breadcrumb[] = [{ label: section.label, href: section.href }];
  let currentPath = section.href;

  for (const segment of rest) {
    currentPath += `/${segment}`;

    const knownLabel = segmentLabels.get(segment);

    if (!knownLabel && section.hasDetailPage === false) {
      continue;
    }

    trail.push({ label: knownLabel ?? dynamicSegmentLabel, href: currentPath });
  }

  if (trail.length < 2) {
    return [];
  }

  return trail.map((crumb, index) => (index === trail.length - 1 ? { label: crumb.label } : crumb));
}
