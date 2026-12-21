# Design

## Context

Veja `proposal.md` para a motivação e o escopo. O que já existe e condiciona o desenho:

- `StudentVisibilityService.open` aplica `RG-07` a `RG-09` e `RG-17` e responde o mesmo `404` para aluno inexistente e aluno fora do escopo.
- `RolePermissions` já tem `STUDENTS_VIEW` (todos) e `STUDENTS_PRINT_RECORD` (só a psicopedagoga).
- O banco guarda o histórico: `student_class_enrollments.ended_at` e `student_guardians.unlinked_at`.
- A foto é um arquivo do dono `STUDENT_PHOTO`, servido pelo BFF em `/api/files/[id]/content`.
- O aluno escolhido pelo responsável vem de `getSelectedStudent()`, e "Trocar aluno" já está no cabeçalho do sistema.
- `route-access.config.ts` restringe `/students/[id]` à psicopedagoga e ao professor. Os outros perfis veem "Acesso negado", o que contraria a seção 6.4 do PRD.
- O Vitest roda só `*.test.ts`, sem DOM. A regra de tela que precisa de teste fica em função pura.

## Goals / Non-Goals

**Goals:**

- Campo proibido ausente da resposta do backend, e não só escondido na tela.
- Aba nova entra com uma rota e um item na lista de abas, sem mexer nas existentes.
- Versão impressa e registro prontos para as próximas impressões.

**Non-Goals:**

- Montar abas, ações ou permissões das fases 2 a 4.
- Gerar PDF no servidor.

## Decisions

### 1. Uma resposta por perfil

`StudentProfileResponse` é uma interface selada com quatro records. O campo `view` diz qual é:

| `view` | Cabeçalho | Dados pessoais | Responsáveis | Históricos |
| --- | --- | --- | --- | --- |
| `PSYCHOPEDAGOGUE` | com idade | todos | nome, parentesco, telefone e e-mail | turmas e responsáveis |
| `TEACHER` | sem idade | não tem | não tem | não tem |
| `STUDENT` | com idade | todos | nome, parentesco e telefone | não tem |
| `GUARDIAN` | com idade | sem e-mail acadêmico | nome e parentesco | não tem |

O cabeçalho traz `id`, `name`, `photoFileId`, `schoolClass`, `difficulties` e `status`. Dados pessoais são `birthDate`, `phone`, `address`, `city`, `personalEmail` e `academicEmail`. Cada dificuldade leva só `id`, `name` e `description`.

- Racional: um campo novo só chega ao professor se alguém o colocar no record dele.
- Alternativa rejeitada: uma resposta única com campos nulos. Revela que o campo existe e depende de lembrar de limpar cada um.

### 2. Endpoints

```text
GET  /students/{id}/profile         perfil do aluno, conforme quem pede
GET  /me/student-profile            perfil do próprio aluno; outro perfil recebe 403
POST /students/{id}/record-prints   registra a impressão da ficha; 201 com printedAt
```

- Racional: `/students/{id}` fica livre para o cadastro da `T07`. O aluno não conhece o id do próprio cadastro, por isso existe a rota em `/me`, ao lado de `/me/students`.
- Alternativa rejeitada: devolver o id do aluno na sessão. Muda o contrato de autenticação para atender uma tela.

### 3. Leitura no módulo `students`

`StudentProfileService` primeiro chama `StudentVisibilityService.open`. Só depois lê os dados em `StudentProfileRepository`, e só os blocos que o perfil recebe. A idade são anos completos entre o nascimento e hoje em `America/Sao_Paulo`, com o `Clock` do projeto. As dificuldades saem em ordem de nome sem diferenciar acento, com `immutable_unaccent`.

- Racional: a visibilidade continua em um lugar só, e telefone de responsável não é nem consultado para o professor.
- Alternativa rejeitada: repetir a regra de visibilidade na consulta do perfil. As duas poderiam divergir.

### 4. Rotas e abas

```text
app/(admin)/students/[id]/(profile)/layout.tsx   cabeçalho, ações e abas
app/(admin)/students/[id]/(profile)/page.tsx     Dados pessoais e escolares
app/(admin)/profile/layout.tsx                   o mesmo, para aluno e responsável
app/(admin)/profile/page.tsx
```

O grupo `(profile)` deixa `/students/[id]/edit` sem o cabeçalho do perfil. A lista `profileTabs` tem, para cada aba, o segmento, o rótulo, os perfis e as bases em que aparece. A #60 cria as rotas e acrescenta dois itens. Layout e página usam a mesma leitura com `cache` do React, então é uma chamada ao backend por requisição.

As abas são links com `aria-current="page"` em todas as larguras, com rolagem horizontal na tela estreita. O §7.5 do design system pede uma grade de cartões na tela estreita, mas o PRD manda abrir direto a aba de dados e manter o cabeçalho.

- Alternativa rejeitada: `?tab=`. A seção 14 do frontend prefere rotas, e a issue também.

### 5. Acesso à rota

A regra de `/students/[id]` passa a aceitar os quatro perfis com `STUDENTS_VIEW`. As de `/students`, `/students/new` e `/students/[id]/edit` não mudam. O id malformado vira "Não encontrado" sem chamar o backend. Aluno e responsável que abrem o endereço de um aluno que podem ver encontram o perfil normalmente.

- Racional: o PRD diz que "Acesso negado" não se aplica a esta tela.
- Alternativa rejeitada: manter a regra atual. Reprova dois critérios da seção 11.

Em `/profile`, o responsável sem aluno escolhido vai para a escolha em `/` (`STUDENT_CHOICE_PATH`).

### 6. Ações conforme a entrega

"Imprimir ficha" aparece com `STUDENTS_PRINT_RECORD`. "Editar" não entra nesta change: a #56 acrescenta o botão junto com o formulário.

- Racional: `RN-04`.
- Alternativa rejeitada: botão que leva a "Indisponível".

### 7. Impressão pelo navegador

1. O clique chama a Server Action, que registra a impressão e recebe `printedAt`.
2. A tela monta a ficha direto no `body`, com `data-print-root`, e espera a foto carregar ou falhar.
3. A tela chama `window.print()` e libera o botão. A ficha, que não aparece na tela, sai na próxima interação do usuário. O evento `afterprint` não é usado, porque alguns navegadores não o disparam ou o disparam com a prévia ainda aberta.

`PrintDocument`, em `shared`, recebe título, data, conteúdo e se é confidencial. Ele mostra "IFPB Campus Esperança", "PSIF", a data em dd/mm/aaaa e, quando pedido, "Documento confidencial". O CSS de impressão esconde o resto da página enquanto existir `data-print-root` e usa sempre as cores do tema claro. Se o registro falhar, a impressão não abre e a tela mostra o erro.

A ficha traz o cabeçalho e o conteúdo da aba. Os históricos ficam fora da ficha até a equipe decidir (ver as dúvidas).

- Alternativa rejeitada: PDF no servidor. Exige biblioteca e modelo separados da tela.
- Alternativa rejeitada: perguntar depois se imprimiu. O registro passa a depender da resposta.

### 8. Registro das impressões

```text
document_prints
  id             uuid PK
  document_type  varchar(40)   STUDENT_RECORD nesta change
  student_id     uuid FK students
  printed_by     uuid FK users
  printed_at     timestamptz
  idx_document_prints_student_id
```

O módulo `printing` expõe `DocumentPrintService.register`. Cada tela tem o próprio endpoint, com a permissão dela, e chama esse serviço.

- Racional: a permissão muda por documento, mas o registro é igual.
- Alternativa rejeitada: um endpoint genérico que recebe o tipo. Precisaria de uma regra de permissão por tipo antes de existir o segundo documento.

## Risks / Trade-offs

- **Cancelar a janela de impressão também deixa registro** → o navegador não informa o cancelamento. O registro a mais foi preferido a uma impressão sem registro.
- **O atalho do navegador imprime a tela sem registrar** → não há como bloquear. A ficha só é montada depois do registro, então o atalho nunca imprime a ficha.
- **Foto ausente no papel** → a impressão espera a foto, e a falha mostra as iniciais.
- **Client gerado com união de tipos** → um teste de contrato confere as quatro formas no OpenAPI antes de gerar o client.
- **Conflito com a #71 em `navigation.config.ts`** → a mudança aqui são dois valores de `available`.

## Open Questions

- **E-mail acadêmico para o responsável**: 7.1.1 cita esse e-mail só para o aluno, e a `T07` o trata como dado de acesso. Provisório: não enviar ao responsável.
- **Históricos na ficha impressa**: a `RN-17` manda imprimir o conteúdo da aba, e 7.1.1 põe os históricos nela. Provisório: ficam fora, para a ficha não levar contatos de quem foi desvinculado.
- **Aluno sem turma**: o PRD não tem texto. Provisório: "Sem turma".
