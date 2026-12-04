export function normalizeText(value: string): string {
  return value
    .normalize("NFD")
    .replace(/\p{Diacritic}/gu, "")
    .toLocaleLowerCase("pt-BR")
    .trim();
}

export function includesText(source: string, search: string): boolean {
  return normalizeText(source).includes(normalizeText(search));
}
