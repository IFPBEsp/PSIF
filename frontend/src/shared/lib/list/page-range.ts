import type { PageResponse } from "@/shared/types/page-response";

const numberFormatter = new Intl.NumberFormat("pt-BR");

type PageInfo = Pick<PageResponse<unknown>, "page" | "size" | "totalElements">;

export function describePageRange({ page, size, totalElements }: PageInfo): string {
  if (totalElements === 0) {
    return "Nenhum resultado";
  }

  const first = page * size + 1;
  const last = Math.min((page + 1) * size, totalElements);
  const total = numberFormatter.format(totalElements);
  const noun = totalElements === 1 ? "resultado" : "resultados";

  return `Mostrando ${numberFormatter.format(first)}–${numberFormatter.format(last)} de ${total} ${noun}`;
}
