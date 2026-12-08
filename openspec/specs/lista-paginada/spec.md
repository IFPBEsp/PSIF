# lista-paginada Specification

## Purpose
Lista das telas de cadastro, paginada, ordenada e filtrada no servidor, com busca, filtros no link, estados vazio e carregando e versão em cartões no celular. Vale para todas as listas da fase 1 (RG-19 a RG-22, RG-26 e RG-33).

## Requirements
### Requirement: Paginação no servidor
A lista SHALL mostrar 20 itens por página, o intervalo exibido e o total de resultados, a partir da página que o servidor devolve. A página atual MUST ficar no link.

#### Scenario: Lista com várias páginas
- **WHEN** o servidor devolve a primeira página de 45 resultados
- **THEN** a lista mostra "Mostrando 1–20 de 45 resultados" e a ação de ir para a próxima página

#### Scenario: Última página
- **WHEN** o usuário está na última página
- **THEN** a ação de ir para a próxima página fica indisponível

#### Scenario: Uma página só
- **WHEN** todos os resultados cabem em uma página
- **THEN** a lista mostra o total e não mostra as ações de paginação

#### Scenario: Link copiado
- **WHEN** alguém abre um link copiado da lista na página 3
- **THEN** a lista abre na página 3

#### Scenario: Página que deixou de existir
- **WHEN** o usuário está numa página além da última, por exemplo depois de inativar o único item dela
- **THEN** a lista diz "Esta página não tem mais resultados." e oferece "Ir para a última página", sem dizer que não há registros

#### Scenario: Página inválida no link
- **WHEN** o link traz uma página negativa ou que não é número
- **THEN** a lista abre na primeira página

### Requirement: Ordenação no servidor
O cabeçalho de uma coluna ordenável SHALL alternar a ordenação crescente e decrescente, guardar a ordenação no link e anunciar o sentido para leitor de tela.

#### Scenario: Ordenar por uma coluna
- **WHEN** o usuário aciona o cabeçalho de uma coluna ordenável
- **THEN** a lista é pedida ao servidor ordenada por essa coluna e o cabeçalho indica o sentido

#### Scenario: Inverter o sentido
- **WHEN** o usuário aciona de novo o cabeçalho da coluna já ordenada
- **THEN** o sentido da ordenação se inverte

#### Scenario: Ordenar no celular
- **WHEN** a lista aparece em cartões, sem cabeçalho de tabela
- **THEN** aparece "Ordenar por" com as colunas ordenáveis, e cada uma indica o sentido atual

### Requirement: Busca por texto
A busca SHALL começar a partir de 2 caracteres, esperar o usuário parar de digitar antes de pedir ao servidor e ignorar maiúsculas, minúsculas e acentos. Uma busca nova MUST voltar para a primeira página.

#### Scenario: Menos de 2 caracteres
- **WHEN** o usuário digita 1 caractere
- **THEN** a lista não é filtrada e aparece a orientação "Digite pelo menos 2 caracteres para pesquisar."

#### Scenario: Digitação contínua
- **WHEN** o usuário digita "inf" sem pausa
- **THEN** o servidor recebe um pedido só, com "inf", depois que a digitação para

#### Scenario: Limpar a busca
- **WHEN** o usuário aperta Esc ou aciona "Limpar busca"
- **THEN** o campo fica vazio e a lista volta sem o filtro de texto

#### Scenario: Limpar sem busca ativa
- **WHEN** o campo tem menos de 2 caracteres e o usuário aciona "Limpar busca"
- **THEN** o campo fica vazio e a lista continua na mesma página, sem pedir nada ao servidor

### Requirement: Filtros no link
Os filtros ativos SHALL ficar visíveis, poder ser removidos um a um ou todos de uma vez, e ficar no link para que voltar à lista ou abrir um link copiado mantenha os mesmos filtros.

#### Scenario: Remover um filtro
- **WHEN** o usuário remove o filtro "Situação: Todos"
- **THEN** só esse filtro sai e a lista volta para a primeira página

#### Scenario: Limpar filtros
- **WHEN** o usuário aciona "Limpar filtros"
- **THEN** a busca e todos os filtros saem de uma vez

#### Scenario: Voltar para a lista
- **WHEN** o usuário abre um item e volta para a lista
- **THEN** a busca, os filtros, a ordenação e a página continuam os mesmos

### Requirement: Lista vazia
A lista vazia SHALL distinguir três casos: sem registros com a ação principal, sem registros para quem não pode criar, e sem resultado por causa dos filtros.

#### Scenario: Sem registros, com permissão de criar
- **WHEN** não há nenhum registro e o usuário pode criar
- **THEN** a lista mostra a mensagem e a ação principal

#### Scenario: Sem registros, sem permissão de criar
- **WHEN** não há nenhum registro e o usuário não pode criar
- **THEN** a lista mostra só a mensagem

#### Scenario: Sem resultado por causa dos filtros
- **WHEN** a busca ou os filtros não encontram nada
- **THEN** a lista mostra a mensagem e a ação "Limpar filtros"

### Requirement: Carregamento da lista
Enquanto carrega, a lista SHALL mostrar os títulos das colunas e a forma das linhas, sem dados, e um aviso de carregamento que o leitor de tela anuncia.

#### Scenario: Primeira carga
- **WHEN** a lista ainda não recebeu dados
- **THEN** aparecem os títulos reais das colunas, linhas de esqueleto e o aviso "Carregando lista…"

#### Scenario: Carregamento no celular
- **WHEN** a lista que vai aparecer em cartões carrega em tela estreita
- **THEN** o esqueleto tem a forma de cartões, não de tabela

#### Scenario: Troca de página ou filtro
- **WHEN** o usuário troca de página ou de filtro e o servidor ainda não respondeu
- **THEN** a lista atual continua visível e marcada como ocupada

### Requirement: Situação e linha inativa
A lista SHALL mostrar a situação de cada registro com texto, sem depender só de cor, e mostrar registros inativos com cor mais fraca.

#### Scenario: Registro inativo
- **WHEN** um registro está inativo
- **THEN** a linha aparece em cor mais fraca e a situação diz "Inativo"

### Requirement: Lista no celular e no teclado
A lista SHALL funcionar a partir de 320px de largura sem rolagem horizontal da página, e todas as ações MUST ser alcançáveis e acionáveis só com o teclado.

#### Scenario: Tela estreita
- **WHEN** a lista é aberta no celular e a tela fornece a forma em cartões
- **THEN** cada registro aparece como cartão no lugar da linha da tabela

#### Scenario: Só teclado
- **WHEN** o usuário navega com Tab
- **THEN** busca, filtros, cabeçalhos ordenáveis, ações da linha e paginação recebem foco visível na ordem da tela

