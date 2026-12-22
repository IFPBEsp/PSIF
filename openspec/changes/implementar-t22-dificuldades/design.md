# Design

## Context

Veja `proposal.md` (Why) e as specs `gestao-dificuldades` e `tela-dificuldades`. A fonte das regras é o PRD da T22 em `docs/prds`.

A base já oferece paginação, busca, situação, auditoria e tradução de conflito de unicidade em `shared` no backend, e lista, formulário, confirmação e aviso de alterações não salvas em `shared` no frontend. As colunas `characteristics` e `more_info` são `text`, sem limite no banco.

## Goals / Non-Goals

**Goals:**

- Cumprir os critérios da seção 11 do PRD que dependem só desta tela.
- Manter as mesmas regras e mensagens na API e no formulário.
- Deixar o cadastro pronto para ser aberto dentro da T07.

**Non-Goals:**

- Mudar o banco ou as peças de `shared`.
- Entregar as partes da T06, da T07 e da T08 que usam o catálogo.

## Decisions

### Limite de 2000 caracteres nos textos opcionais
"Características" e "Mais informações" aceitam até 2000 caracteres, com validação na requisição, no domínio e no formulário, e a mesma mensagem nos dois lados.
- Racional: sem limite, uma única requisição pode gravar um texto enorme numa coluna `text`, e a lista devolve esses campos em cada item.
- Alternativa rejeitada: mudar a coluna para `varchar(2000)`. Exige migration e não melhora a mensagem para quem preenche.

### Client gerado como fonte de endereços e tipos
A tela usa as funções `get…Url` e os tipos do Orval, e faz a chamada por `authenticatedFetch`. A feature só traduz os filtros da tela para os parâmetros da API.
- Racional: uma mudança no contrato aparece como erro de tipo ao gerar o client de novo.
- Alternativa rejeitada: endereços e tipos escritos à mão. Eles deixam de acompanhar a API sem nenhum aviso.
- Ajuste: o Orval perde o nulo de `createdBy` e `updatedBy`, então o tipo `Difficulty` da feature devolve esse nulo.

### Validação ao sair do campo
O formulário valida quando a pessoa sai do campo e, depois de tentar salvar, a cada mudança. O campo "Tipo" valida ao fechar a lista de opções e também ao receber o valor.
- Racional: o erro aparece perto de onde a pessoa está, sem acusar um campo que ela ainda não visitou. O componente de seleção fecha antes de entregar o valor, e validar só no fechamento deixaria o erro na tela depois da escolha.
- Alternativa rejeitada: validar só ao salvar. A pessoa descobre todos os erros de uma vez, no fim.

### Contagem de alunos em uma consulta por página
A quantidade de alunos ativos vinculados sai de uma única consulta para todas as dificuldades da página.
- Racional: o custo não cresce com o número de linhas.
- Alternativa rejeitada: contar dificuldade por dificuldade. Seriam até 20 consultas a mais por página.

### Lista de ativas separada da listagem
As dificuldades ativas para escolha têm uma consulta própria, sem paginação e só com id, nome, tipo e descrição.
- Racional: o cadastro de aluno precisa de todas as opções de uma vez e não usa auditoria nem contagem.
- Alternativa rejeitada: reaproveitar a listagem paginada. A T07 teria que percorrer páginas para montar as opções.

### Unicidade verificada antes e garantida pelo banco
O nome é conferido antes de salvar e o índice único do banco cobre dois cadastros simultâneos. Os dois casos devolvem o mesmo erro no campo "Nome".
- Racional: a conferência sozinha deixa passar duas requisições ao mesmo tempo.
- Alternativa rejeitada: confiar só no índice. Todo nome repetido dependeria de uma falha de gravação para ser percebido.

### Formulário em rota própria, com volta para os filtros
Cadastro e edição têm rota própria. Os links de cadastro e de edição levam o endereço da lista (`withListReturn` e `useListHref` de `shared`), e o formulário só aceita retorno para a própria lista (`resolveListReturn`). A edição volta com os filtros; o cadastro volta para a lista padrão, onde a dificuldade nova (Ativa) aparece, como em Cursos e Equipe. O item "Dificuldades" do menu tem `hasDetailPage: false`, então a trilha da edição é "Dificuldades › Editar".
- Racional: mantém os filtros ao voltar (RG-21), impede que o link leve a outro site e segue o padrão das telas que já estão na `dev`.
- Alternativa rejeitada: formulário em diálogo sobre a lista. Perde o link próprio.

### Aviso de sucesso pelo `notify`
Cadastro, edição, inativação e reativação mostram o aviso temporário do `notify` de `shared` (§10.2). O cadastro em diálogo (RN-05) também mostra "Dificuldade cadastrada" antes de devolver a dificuldade para a tela que o abriu.
- Racional: a #71 trouxe o aviso temporário para a `dev`. Usá-lo deixa a T22 igual às outras telas e tira o aviso pelo endereço (`?notice=`).
- Alternativa rejeitada: manter o aviso próprio na lista. Seria uma segunda forma de aviso no sistema.

## Risks / Trade-offs

- [O client gerado muda também em outras branches de tela] → em conflito, integrar a base e rodar `pnpm api:generate` de novo, sem resolver à mão.
- [Um texto já gravado com mais de 2000 caracteres não poderia ser salvo de novo sem ser reduzido] → a tela é a primeira a gravar esses campos, e a mensagem diz o que fazer.
- [O diálogo de cadastro ainda não é usado por nenhuma tela] → a T07 valida o fluxo da RN-05 de ponta a ponta quando for integrada.

## Open Questions

- Limite dos textos opcionais: o PRD não define tamanho para "Características" e "Mais informações". Os 2000 caracteres e o texto das duas mensagens precisam entrar no PRD da T22.
