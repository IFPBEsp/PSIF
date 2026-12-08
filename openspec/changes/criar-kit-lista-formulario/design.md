## Context

O frontend tem Next.js 16 com App Router, React 19, Tailwind v4 e shadcn/ui ligados aos tokens do design system do PSIF. Até a #46 não havia peça compartilhada de lista nem de formulário. O backend devolve listas no formato `PageResponse<T>` e erros no formato `ProblemDetail`, convertidos no BFF para `ApiError` por `mapApiError`. A `docs/frontend/architecture-and-stack.md` já define paginação no servidor, estado na URL e busca com debounce (seção 13).

O endpoint de Cursos (#45) ainda não existe. O kit precisa ficar pronto e testado sem dados reais e sem mock de endpoint.

## Goals / Non-Goals

**Goals:**

- Peças de lista e formulário em `shared` que qualquer tela de cadastro monta sem reescrever comportamento.
- Cumprir RG-18 a RG-23, RG-26, RG-29 e RG-33 dentro das peças, para que a tela não precise lembrar delas.
- Seguir o design system: tokens, alvo de toque, foco visível, folha no celular e diálogo no computador.

**Non-Goals:**

- Tela T20 Cursos, chamadas ao backend e Server Actions de Cursos.
- Busca de dados no client com TanStack Query. Entra só o provider, para as telas que precisarem.
- Paginação com números de página.

## Decisions

### Estado da lista na URL com `nuqs`
Página, busca, ordenação e filtros ficam na URL, lidos no servidor por `createLoader` e no client por `useQueryStates` com `shallow: false` e `history: "replace"`.
- Racional: a RG-21 pede que voltar e abrir um link copiado mantenham os filtros. Com `shallow: false`, o Server Component busca a página nova sem estado duplicado no client. `replace` evita encher o histórico a cada letra.
- Alternativa rejeitada: estado em `useState` com sincronização manual de `useSearchParams`. Repete parsing e serialização em cada tela.

### DataTable recebe `PageResponse<T>` por props
A tabela não busca dados. Recebe a página pronta, as colunas e callbacks de página e ordenação. O TanStack Table monta as colunas e as linhas, sem as features de paginação e ordenação dele: as duas vêm do servidor e o cabeçalho ordenável só chama o callback.
- Racional: a tela decide se busca no servidor ou no client. A tabela fica testável sem rede, o que permite fechar a #46 antes da #45.
- Alternativa rejeitada: DataTable com `useQuery` interno. Acopla a tabela a um jeito de buscar e obriga mock para mostrar.

### Cartões no celular por `renderCard`
Com `renderCard`, a tabela vira lista de cartões abaixo de `md`. Sem ele, a tabela rola dentro do próprio cartão.
- Racional: tabela larga em 320px força rolagem horizontal da página, proibida pelo design system.
- Alternativa rejeitada: esconder colunas no celular. Perde informação sem aviso.

### Busca com rascunho local e debounce de 300 ms
O campo guarda o texto digitado e só envia o termo normalizado depois da pausa, a partir de 2 caracteres. O componente lembra o último termo enviado para não reenviar quando a URL atualiza.
- Racional: evita uma chamada por letra e a corrida em que a URL antiga sobrescreve o que o usuário acabou de digitar.
- Alternativa rejeitada: o campo controlado direto pela URL. Cada letra vira navegação e o cursor pula.

### React Hook Form com Zod e `applyApiError`
O schema Zod valida no client. `useApiFormSubmit` chama a Server Action, que devolve `ActionResult<T>`; em erro, `applyApiError` leva os campos do `ApiError` para `setError` e devolve o que sobrou como aviso geral. Falha de rede vira "Sem conexão" ou "Erro inesperado", conforme `navigator.onLine`.
- Racional: um caminho só para erro de campo, erro geral e falha de rede, e o formulário nunca é limpo em falha (RG-29).
- Alternativa rejeitada: lançar exceção na Server Action. O Next esconde a mensagem em produção e o campo não recebe o erro.

### Aviso de alterações não salvas sem API de roteador
O guarda intercepta clique em link na fase de captura, `beforeunload` e Voltar do navegador com uma entrada extra no histórico.
- Racional: o App Router não oferece evento de saída de rota. Interceptar o clique cobre o menu e os links sem mexer em cada um.
- Alternativa rejeitada: envolver `router.push` em toda a aplicação. Não cobre links nem Voltar.

### Diálogo responsivo único
`ResponsiveDialog` abre `Drawer` (vaul) abaixo de `md` e `Dialog` (Radix) acima. ConfirmDialog, aviso de alterações não salvas, senha provisória e Combobox usam a mesma regra.
- Racional: o design system pede folha no celular e diálogo no computador. Uma peça só evita divergência.
- Alternativa rejeitada: escolher por tela. Cada tela repetiria a detecção.

### Componentes do shadcn adaptados na origem
Os componentes em `shared/components/ui` foram ajustados aos tokens (alvo de 44px no toque e 32px no mouse, foco do token, raios e cores por papel), em vez de sobrescrever classes em cada uso.
- Racional: o lint do design system confere a tela; a correção na origem vale para todo uso.
- Alternativa rejeitada: manter o shadcn original e corrigir por `className`. Espalha exceções.

### Ajustes da revisão

As decisões abaixo saíram da revisão do kit e corrigem defeitos achados nela.

#### Confirmação fica aberta quando `onConfirm` devolve `false`
`ConfirmDialog` fecha quando `onConfirm` termina, a menos que ele devolva `false` ou lance erro.
- Racional: `runAction` devolve `{ ok: false }` e nunca lança. Sem o retorno, a confirmação fechava antes de mostrar o motivo da recusa.
- Alternativa rejeitada: exigir que a tela lance erro para manter aberta. Contraria o padrão `ActionResult` do próprio kit.

#### Foco volta para quem abriu a janela
`useReturnFocus` guarda o elemento focado quando a janela abre e devolve o foco a ele ao fechar. `ResponsiveDialog` e a folha do Combobox usam o hook.
- Racional: o Radix só devolve o foco a um `DialogTrigger`. A confirmação abre por botão comum, por menu de linha ou pelo guarda de navegação, e o foco caía no `body`.
- Alternativa rejeitada: exigir `DialogTrigger` em toda tela. Não serve para a janela aberta pelo guarda ou por código.

#### Salvar bloqueado depois do sucesso
`useApiFormSubmit` devolve `succeeded`, que a tela passa para `FormSubmitButton`. O botão fica bloqueado até o usuário alterar algum campo.
- Racional: depois do sucesso, a tela ainda navega ou mostra a senha provisória, e um segundo clique criaria registro duplicado.
- Alternativa rejeitada: `formState.isSubmitSuccessful`. Fica verdadeiro mesmo quando o servidor recusa com aviso geral, e o botão travaria no erro.

#### Saída sem entrada extra no histórico
O guarda sai com `router.replace` quando existe a entrada extra que ele criou, e `allowNavigation(href)` libera e navega de uma vez depois de salvar.
- Racional: com `router.push`, a entrada extra ficava no histórico e o usuário precisava de dois Voltar para sair do formulário.
- Alternativa rejeitada: remover a entrada com `history.back()` antes de navegar. É assíncrono e disputa com a navegação seguinte.

#### Página fora do intervalo e página inválida
O parser de página aceita só inteiro maior ou igual a zero. Quando o servidor devolve página vazia com `totalElements > 0`, a tabela oferece "Ir para a última página" no lugar do estado vazio.
- Racional: inativar o último item de uma página ou abrir um link antigo deixava a lista dizendo que não havia registros, sem como voltar.
- Alternativa rejeitada: redirecionar no servidor. Cada tela teria que repetir a regra.

#### Ordenação e esqueleto em cartões no celular
Com `renderCard`, a tabela mostra "Ordenar por" acima dos cartões, e `TableSkeleton` aceita `cards` para carregar na mesma forma.
- Racional: sem cabeçalho de tabela, não havia como ordenar no celular (RG-26), e o esqueleto em tabela mudava de forma ao chegar os dados (RG-33).
- Alternativa rejeitada: esconder a ordenação no celular. Tira uma função da tela estreita.

#### Foco do campo pelo contêiner
O anel de foco dos campos usa `focus-within` com anel interno, e vai para o contêiner quando o campo tem ícone ou botão dentro, como pede a §20.5 do design system. Com erro, o anel usa a cor de perigo.
- Racional: o contorno global com offset marcava só o `<input>` e ignorava o erro.
- Alternativa rejeitada: manter o contorno global. Não segue o design system, que é critério de aceite da #46.

#### Mensagens fixas para 401, 403 e 404
No aviso do formulário, 401, 403 e 404 usam as mensagens da T26. O texto do servidor só aparece em erro de validação e de regra de negócio.
- Racional: a RG-24 proíbe detalhe técnico, e o texto padrão do Spring Security vem em inglês.
- Alternativa rejeitada: redirecionar para o login dentro do kit. Os estados de tela inteira são da #47.

#### Título centralizado em folha e diálogo
O título de folha e de diálogo fica centralizado, como pede a §4.3 do design system. O design aprovado no Claude mostrava o título à esquerda; vale o design system.

### Ajustes da segunda revisão

As decisões abaixo saíram da segunda revisão, que conferiu o kit contra a #46, as specs e o código.

#### Entrada extra do histórico marcada no `history.state`
O guarda marca a entrada que cria com uma chave no `history.state` e decide pela marca se está nela: para sair com `router.replace`, para voltar duas entradas e para não criar outra. Quando o formulário deixa de ter alterações ou sai da tela sem navegar, o guarda remove a entrada com `history.back()`, mas só se a entrada atual ainda tem a marca e nenhuma saída está em andamento. A remoção espera um ciclo, e o guarda a cancela se voltar a vigiar logo em seguida.
- Racional: com uma `ref`, a entrada ficava para trás quando o usuário desfazia a alteração ou o formulário sumia, e o Voltar seguinte não saía da página. A marca vale também depois de um Voltar, quando a `ref` já não corresponde ao histórico.
- Alternativa rejeitada: remover a entrada na hora, sem esperar. No modo estrito do React, a montagem dupla removia e criava a entrada em sequência, e o `popstate` da remoção abria a confirmação sem motivo.

#### Erros de campo aninhados
`applyApiError` recebe os valores do formulário e procura o caminho do campo do servidor neles, trocando `[0]` por `.0`. O `fieldMap` só vale para chaves próprias.
- Racional: a lista de campos vinha só do primeiro nível, e erro em `contacts[0].phone` caía no aviso geral. Sem a checagem de chave própria, um campo chamado `toString` casava com o protótipo do objeto.
- Alternativa rejeitada: exigir `fieldMap` para todo campo aninhado. Cada tela repetiria o caminho que já está nos valores.

#### Falha lançada na confirmação vira aviso
Quando `onConfirm` lança erro, a confirmação continua aberta e mostra "Sem conexão" ou "Erro inesperado", conforme `navigator.onLine`. O aviso some ao confirmar de novo ou ao reabrir. A prop `error` da tela tem prioridade.
- Racional: o erro era engolido e a confirmação ficava aberta sem dizer o que aconteceu (RG-24).
- Alternativa rejeitada: deixar a tela tratar a exceção. Cada tela repetiria o mesmo `try`.

#### Foco ao abrir a folha
A folha do celular abre com `autoFocus` do vaul, em `ResponsiveDialog` e no Combobox. A confirmação destrutiva leva o foco ao botão de manter e o Combobox, à busca.
- Racional: sem `autoFocus`, o vaul cancela o foco de abertura, o foco ficava atrás da folha e a confirmação destrutiva não focava o botão de manter no celular.
- Alternativa rejeitada: o Combobox usar `ResponsiveDialog` no celular. No computador ele abre em `Popover`, e a folha dele não tem descrição visível nem rodapé.

#### Combobox ligado ao formulário
O Combobox recebe `ref` e `onBlur` e os passa ao botão que o abre.
- Racional: sem `ref`, o React Hook Form não levava o foco ao Combobox com erro, e sem `onBlur` o campo não ficava marcado como tocado.

#### Estilo de campo em um lugar só
`field-styles.ts` guarda as classes da superfície do campo, do foco, do erro, do texto e do estado bloqueado. `Input`, `SelectTrigger`, o botão do Combobox e o contêiner da senha provisória usam as mesmas constantes.
- Racional: as quatro peças repetiam a mesma lista de classes, e uma mudança de foco ou de erro precisava ser feita em quatro lugares.
- Alternativa rejeitada: o Combobox e a senha provisória usarem o `Input` por dentro. São botão e contêiner, não campo de texto.

#### Telefone com DDD 55
O código do país só é retirado quando o texto não começa com o parêntese da máscara, ou seja, quando é colado ou digitado sem máscara.
- Racional: com o campo completo em "(55) 99999-1111", um dígito a mais virava 12 dígitos começando por 55, e o número perdia o DDD.

#### Limpar busca sem busca ativa
"Limpar busca" e Esc só avisam a lista quando havia busca no link ou a caminho dele.
- Racional: limpar 1 caractere, que nunca virou busca, voltava a lista para a primeira página.

#### Mensagens de data e telefone
A data tem duas mensagens: formato errado e data que não existe. O telefone cita os dois formatos da RG-18, celular e fixo, numa constante só para os dois schemas.
- Racional: "31/04/2026" está no formato certo, e a mensagem de formato não dizia o que corrigir. O telefone aceitava fixo, mas a mensagem só citava celular.

## Risks / Trade-offs

- [Guarda de navegação depende de clique em `<a>` e do histórico] Mitigação: `requestNavigation` para navegação feita por código, e o teste de `isGuardedNavigation` cobre clique com tecla modificadora, link que abre fora ou baixa arquivo, âncora e mesma página.
- [TanStack Table v9 ainda é nova, com API diferente da v8] Mitigação: uso restrito a colunas de exibição, isolado em `data-table.tsx`.
- [Kit sem tela real antes da #45] Mitigação: testes das funções puras e verificação visual no design do Claude; a T20 valida a integração quando o endpoint entrar.
- [Diálogos, Combobox e teclado verificados só em Chrome headless] Mitigação: o roteiro automatizado cobriu teclado, 360px e 320px; a T20 repete a verificação em tela real quando a #45 entrar.
- [Next.js 16.4.2 tem vulnerabilidade conhecida e o `next build` para na primeira execução com aviso] Mitigação: a segunda execução conclui; a atualização do Next fica fora da #46 e é decisão do time.
- [A entrada extra do guarda fica no histórico quando a tela sai por `router.push` direto ou por `allowNavigation()` sem `href`] Mitigação: a seção 10 de `docs/frontend/architecture-and-stack.md` manda usar `requestNavigation` e `allowNavigation(href)`, que saem com `router.replace`.
- [Duas cargas de `useQueryStates` com conversão de tipo] Mitigação: a conversão fica dentro de `useListParams` e a tela recebe tipos inferidos dos parsers.

## Open Questions

- Paginação: a versão com números não foi aprovada. Fica Anterior e Próxima até alguém propor outra forma.
- Tamanho dos chips de "Filtros ativos": seguem com 44px; reduzir como as pílulas de filtro fica a decidir.
- Nome da ordenação na URL (`sort=nome,asc` ou `sortBy` e `direction`): segue o padrão que o endpoint da #45 adotar.
- 401 no formulário: hoje mostra "Sua sessão foi encerrada. Entre de novo para continuar." no aviso. A seção 11 de `docs/frontend/architecture-and-stack.md` pede limpar a sessão e ir para o login. Quando a autenticação entrar (#47 e T01), decidir se `useApiFormSubmit` redireciona em vez de mostrar o aviso.
