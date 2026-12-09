import { describe, expect, it } from "vitest";

import { systemStates } from "./system-states";

describe("systemStates", () => {
  it("uses the T26 titles and messages", () => {
    expect(Object.values(systemStates)).toEqual([
      { title: "Não encontrado", message: "Não encontramos o que você procurou." },
      { title: "Acesso negado", message: "Você não tem acesso a esta tela." },
      { title: "Item indisponível", message: "Este item não está mais disponível." },
      {
        title: "Sessão encerrada",
        message: "Sua sessão foi encerrada. Entre de novo para continuar.",
      },
      {
        title: "Acesso desativado",
        message: "Seu acesso foi desativado. Procure a psicopedagoga.",
      },
      {
        title: "Sem conexão",
        message: "Sem conexão com a internet. O que você digitou não foi perdido.",
      },
      { title: "Erro inesperado", message: "Algo deu errado. Tente de novo em alguns minutos." },
    ]);
  });
});
