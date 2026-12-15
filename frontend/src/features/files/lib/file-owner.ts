export type FileOwnerRef = {
  ownerType: string;
  ownerId: string;
};

const OWNER_TYPE_PATTERN = /^[A-Z][A-Z_]{0,39}$/;
const UUID_PATTERN = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;

export function parseFileOwner(params: URLSearchParams): FileOwnerRef | null {
  const ownerType = params.get("ownerType") ?? "";
  const ownerId = params.get("ownerId") ?? "";

  if (!OWNER_TYPE_PATTERN.test(ownerType) || !isUuid(ownerId)) {
    return null;
  }

  return { ownerType, ownerId };
}

export function isUuid(value: string): boolean {
  return UUID_PATTERN.test(value);
}

export function ownerSearchParams(owner: FileOwnerRef): string {
  return new URLSearchParams({ ownerType: owner.ownerType, ownerId: owner.ownerId }).toString();
}

export function fileContentPath(fileId: string): string {
  return `/api/files/${encodeURIComponent(fileId)}/content`;
}
