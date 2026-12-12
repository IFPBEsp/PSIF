# Spec Delta

## Purpose

Define o comportamento comum dos cadastros da API (listagem paginada com busca e filtro de situação, inativação sem exclusão, auditoria, unicidade e erros com campo), para que todas as telas de cadastro da fase 1 se comportem do mesmo jeito.

## ADDED Requirements

### Requirement: Listagem paginada
A listagem de um cadastro SHALL devolver uma página de 20 itens por padrão, com `content`, `page`, `size`, `totalElements` e `totalPages`, e `page` começando em 0 (RG-19). O parâmetro `size` MUST ficar entre 1 e 100.

#### Scenario: Primeira página
- **WHEN** a listagem é pedida sem parâmetros e há 45 registros
- **THEN** a resposta traz 20 itens, `page` 0, `size` 20, `totalElements` 45 e `totalPages` 3

#### Scenario: Última página
- **WHEN** a página 2 é pedida com 45 registros
- **THEN** a resposta traz os 5 últimos itens

#### Scenario: Página depois da última
- **WHEN** a página 9 é pedida com 45 registros
- **THEN** a resposta é de sucesso, sem itens, e mantém `totalElements` 45

#### Scenario: Nenhum resultado
- **WHEN** nenhum registro atende à consulta
- **THEN** a resposta traz `content` vazio, `totalElements` 0 e `totalPages` 0

#### Scenario: Página ou tamanho inválidos
- **WHEN** `page` é negativo, ou `size` é 0 ou maior que 100
- **THEN** a resposta é 400 e indica o campo `page` ou `size` em `fields`

### Requirement: Ordenação da listagem
A listagem SHALL aceitar `sort` no formato `campo,direção` só para os campos que o cadastro libera, e usar a ordenação padrão do cadastro quando `sort` não vem. A ordem MUST ser estável entre páginas.

#### Scenario: Sem ordenação informada
- **WHEN** a listagem é pedida sem `sort`
- **THEN** os itens vêm na ordenação padrão do cadastro

#### Scenario: Campo não liberado
- **WHEN** `sort` indica um campo que o cadastro não libera
- **THEN** a resposta é 400 e indica o campo `sort` em `fields`

#### Scenario: Direção inválida
- **WHEN** `sort` traz uma direção que não é `asc` nem `desc`
- **THEN** a resposta é 400 e indica o campo `sort` em `fields`

#### Scenario: Valores iguais na ordenação
- **WHEN** vários registros têm o mesmo valor no campo ordenado
- **THEN** eles aparecem sempre na mesma ordem, sem repetir nem pular itens entre páginas

### Requirement: Busca por texto
A listagem SHALL filtrar pelo parâmetro `q` ignorando maiúsculas, minúsculas e acentos, e só a partir de 2 caracteres depois de remover os espaços das pontas (RG-20). `q` vazio ou ausente MUST significar sem filtro.

#### Scenario: Busca sem acento
- **WHEN** `q` é "tecnico" e existe um registro com "Técnico" no campo pesquisado
- **THEN** o registro aparece no resultado

#### Scenario: Busca com acento e caixa diferentes
- **WHEN** `q` é "TÉC"
- **THEN** o resultado é o mesmo da busca por "tec"

#### Scenario: Menos de 2 caracteres
- **WHEN** `q` tem 1 caractere
- **THEN** a resposta é 400 e `fields` indica `q` com "Digite pelo menos 2 caracteres para pesquisar."

#### Scenario: Sem busca
- **WHEN** `q` está ausente, vazio ou só com espaços
- **THEN** a listagem não é filtrada por texto

#### Scenario: Caracteres especiais
- **WHEN** `q` contém "%" ou "_"
- **THEN** eles são tratados como texto comum e não como curinga

### Requirement: Filtro de situação
A listagem SHALL filtrar pelo parâmetro `status` com os valores `ATIVOS`, `INATIVOS` e `TODOS`, usando `ATIVOS` quando o parâmetro não vem.

#### Scenario: Padrão
- **WHEN** `status` não é informado
- **THEN** só os registros ativos aparecem

#### Scenario: Inativos
- **WHEN** `status` é `INATIVOS`
- **THEN** só os registros inativos aparecem

#### Scenario: Todos
- **WHEN** `status` é `TODOS`
- **THEN** registros ativos e inativos aparecem

#### Scenario: Valor inválido
- **WHEN** `status` traz um valor fora da lista
- **THEN** a resposta é 400 e indica o campo `status` em `fields`

### Requirement: Inativar e reativar sem exclusão
Os cadastros SHALL mudar de situação entre Ativo e Inativo por inativar e reativar, e MUST NOT oferecer exclusão. O registro e o histórico se mantêm (RG-14).

#### Scenario: Inativar mantém o registro
- **WHEN** um registro ativo é inativado
- **THEN** ele continua com o mesmo identificador, a mesma criação e os mesmos dados, e passa a aparecer só com `status` `INATIVOS` ou `TODOS`

#### Scenario: Reativar
- **WHEN** um registro inativo é reativado
- **THEN** ele volta a Ativo e aparece na listagem padrão

#### Scenario: Repetir a operação
- **WHEN** um registro já inativo é inativado de novo, ou um já ativo é reativado
- **THEN** a resposta é de sucesso e nada muda

#### Scenario: Sem exclusão
- **WHEN** o cliente tenta excluir um registro por DELETE
- **THEN** a resposta é 405 e o registro continua existindo

### Requirement: Auditoria de criação e edição
Toda resposta de um cadastro SHALL trazer quem criou e quando, e quem editou por último e quando, com o usuário da sessão e datas em UTC (RG-15). Registro nunca editado MUST trazer `updatedAt` e `updatedBy` nulos.

#### Scenario: Criação
- **WHEN** um registro é criado
- **THEN** a resposta traz `createdAt` e `createdBy` com o id e o nome do usuário da sessão, e `updatedAt` e `updatedBy` nulos

#### Scenario: Edição
- **WHEN** outro usuário edita o registro
- **THEN** `updatedAt` e `updatedBy` passam a trazer a edição, e `createdAt` e `createdBy` continuam os mesmos

#### Scenario: Mudança de situação conta como alteração
- **WHEN** um registro é inativado ou reativado
- **THEN** `updatedAt` e `updatedBy` registram essa alteração

#### Scenario: Registro nunca editado
- **WHEN** um registro criado não teve alterações
- **THEN** `updatedAt` e `updatedBy` são nulos na listagem e na consulta

### Requirement: Unicidade sem caixa e sem acento
Quando um campo do cadastro é único, a comparação MUST ignorar maiúsculas e minúsculas, e também acentos nos campos de texto livre que o cadastro indicar. O conflito SHALL ser recusado com 409 e o campo afetado.

#### Scenario: Conflito ignorando caixa
- **WHEN** existe um registro com "TIN" e outro é salvo com "tin" num campo único
- **THEN** a resposta é 409 e indica o campo em `fields`

#### Scenario: Conflito ignorando acento
- **WHEN** existe um registro com "Informática" e outro é salvo com "INFORMATICA" num campo único sem acento
- **THEN** a resposta é 409 e indica o campo em `fields`

#### Scenario: Editar sem mudar o campo único
- **WHEN** um registro é editado mantendo o próprio valor do campo único
- **THEN** não há conflito

#### Scenario: Salvamentos simultâneos
- **WHEN** duas requisições salvam o mesmo valor único ao mesmo tempo
- **THEN** uma é aceita e a outra recebe 409, sem erro inesperado

### Requirement: Erro de regra com o campo afetado
Quando uma recusa de regra de negócio ou de conflito se refere a um campo, a resposta SHALL trazer `fields` (campo para mensagem), no mesmo formato do erro de validação, para o formulário marcar o campo. Sem campo afetado, a resposta MUST NOT trazer `fields`.

#### Scenario: Conflito de um campo
- **WHEN** a recusa é um conflito de valor único
- **THEN** a resposta é 409 com `fields` indicando o campo e a mensagem

#### Scenario: Regra de negócio de um campo
- **WHEN** a recusa é uma regra de negócio ligada a um campo
- **THEN** a resposta é 422 com `fields` indicando o campo e a mensagem

#### Scenario: Regra de negócio sem campo
- **WHEN** a recusa é uma regra de negócio que não se liga a um campo
- **THEN** a resposta é 422 sem `fields`, com a mensagem em `detail`

#### Scenario: Validação de entrada
- **WHEN** a entrada tem campos inválidos
- **THEN** a resposta continua 400 com `fields`, como antes
