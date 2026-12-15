const KILOBYTE = 1024;
const MEGABYTE = KILOBYTE * 1024;

export function formatFileSize(bytes: number): string {
  if (bytes >= MEGABYTE) {
    return `${formatDecimal(bytes / MEGABYTE)} MB`;
  }

  return `${Math.max(1, Math.round(bytes / KILOBYTE))} KB`;
}

function formatDecimal(value: number): string {
  return value.toLocaleString("pt-BR", { maximumFractionDigits: 1 });
}
