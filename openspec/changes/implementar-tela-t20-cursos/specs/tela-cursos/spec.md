# Spec Delta

## Purpose

Define a tela T20 Cursos no frontend: a psicopedagoga lista, busca, filtra, cadastra, edita, inativa e reativa cursos, usando só as peças do kit de lista, formulário e confirmação. Serve de referência para as outras telas de cadastro da fase 1.

## ADDED Requirements

### Requirement: Lista de cursos
A tela SHALL listar os cursos com sigla, nome, número de séries e situação, 20 por página, com o total de resultados, ordenados pela sigla de A a Z (RG-19, RN-09). A tela MUST NOT oferecer outra ordenação. Curso inativo aparece com a linha esmaecida e o selo "Inativo". A sigla é o link para a edição do curso (célula-chave do §11.8), e o número de séries fica alinhado à direita, com algarismos tabulares.

#### Scenario: Abrir a tela
- **WHEN** a psicopedagoga abre "Cursos"
- **THEN** a lista mostra sigla, nome, número de séries e situação dos cursos ativos, pela sigla de A a Z

#### Scenario: Mais de 20 cursos
- **WHEN** o filtro encontra 25 cursos
- **THEN** a lista mostra 20 na primeira página, o total de 25 e a ação de ir para a próxima página

#### Scenario: Abrir a edição pela sigla
- **WHEN** a psicopedagoga clica ou toca na sigla de um curso, na tabela ou no cartão
- **THEN** a edição desse curso abre, e voltar retorna à lista com os mesmos filtros

#### Scenario: Celular
- **WHEN** a tela tem largura de celular
- **THEN** cada curso aparece num cartão com sigla, nome, número de séries, situação e ações, sem rolagem horizontal da página

### Requirement: Busca e filtro Situação no link
A busca SHALL procurar por sigla ou nome a partir de 2 caracteres, ignorando maiúsculas e acentos (RG-20). O filtro "Situação" SHALL ter Ativos, Inativos e Todos, com padrão Ativos. Busca, situação e página MUST ficar no link, e os filtros ativos ficam visíveis com "Limpar filtros" (RG-21).

#### Scenario: Buscar
- **WHEN** a psicopedagoga digita "inf" na busca
- **THEN** a lista mostra os cursos com "inf" na sigla ou no nome, ignorando maiúsculas e acentos, a partir da primeira página

#### Scenario: Filtrar inativos
- **WHEN** a psicopedagoga escolhe "Inativos"
- **THEN** a lista mostra só os cursos inativos e o filtro aparece em "Filtros ativos"

#### Scenario: Situação padrão não é filtro ativo
- **WHEN** a lista está em Ativos e sem busca
- **THEN** "Filtros ativos" não aparece

#### Scenario: Limpar filtros
- **WHEN** a psicopedagoga escolhe "Limpar filtros"
- **THEN** a busca fica vazia, a situação volta para Ativos e a lista volta para a primeira página

#### Scenario: Link copiado
- **WHEN** alguém abre em outra aba o link copiado da lista com busca "tec", situação Todos e página 2
- **THEN** a lista abre com a mesma busca, a mesma situação e a mesma página

#### Scenario: Situação inválida no link
- **WHEN** o link traz uma situação que não é Ativos, Inativos nem Todos
- **THEN** a lista abre em Ativos

### Requirement: Estados da lista
A tela SHALL seguir a seção 6.4 do PRD: carregando com títulos e forma da lista (RG-33), vazio sem registro com "Cadastrar curso", vazio por filtro com "Limpar filtros" (RG-22) e erro pelo estado de T26 Estados do sistema.

#### Scenario: Carregando
- **WHEN** a lista ainda está sendo buscada
- **THEN** a tela mostra o título "Cursos", os títulos das colunas sem os dados e o aviso "Carregando lista…"

#### Scenario: Nenhum curso cadastrado
- **WHEN** não há nenhum curso e não há filtro ativo
- **THEN** a tela mostra "Nenhum curso cadastrado." e a ação "Cadastrar curso"

#### Scenario: Nenhum curso com os filtros
- **WHEN** a situação está em Inativos e não há curso inativo
- **THEN** a tela mostra "Nenhum curso encontrado com estes filtros." e "Limpar filtros"

#### Scenario: Falha ao carregar
- **WHEN** o backend não responde ou devolve erro inesperado ao listar
- **THEN** a tela mostra o estado de erro de T26 com "Tentar de novo"

### Requirement: Cadastro e edição de curso
O formulário SHALL ter Sigla (obrigatória, até 10 caracteres), Nome (obrigatório) e Número de séries (obrigatório, de 1 a 4), com as mensagens da seção 9 do PRD. Erros de campo do backend MUST aparecer no campo, e erros sem campo no aviso do formulário. Os campos MUST NOT cortar o texto digitado ou colado: o limite aparece como erro no campo. Ao salvar com sucesso, a tela SHALL mostrar "Curso cadastrado." e voltar para a lista padrão (Ativos, sem busca), onde o curso novo aparece, ou "Curso atualizado." e voltar para a lista com os filtros de antes.

#### Scenario: Cadastro válido
- **WHEN** a psicopedagoga preenche sigla, nome e número de séries válidos e escolhe "Salvar"
- **THEN** o curso é cadastrado como Ativo, aparece "Curso cadastrado." e a tela volta para a lista padrão, sem filtros, com o curso novo

#### Scenario: Cadastro a partir de uma lista filtrada
- **WHEN** a lista está em Inativos ou com uma busca que não combina com o curso novo, e a psicopedagoga cadastra um curso
- **THEN** a tela volta para a lista padrão, sem filtros, e o curso novo aparece

#### Scenario: Campo vazio
- **WHEN** a psicopedagoga tenta salvar com a sigla vazia
- **THEN** nada é enviado e o campo Sigla mostra "Preencha o campo Sigla para salvar o curso."

#### Scenario: Limites no navegador
- **WHEN** a sigla tem 11 caracteres ou o número de séries é 0 ou 5
- **THEN** nada é enviado e o campo mostra a mensagem do limite da seção 9

#### Scenario: Texto colado acima do limite
- **WHEN** a psicopedagoga cola "INFORMATICA" (11 caracteres) na sigla, ou um nome com mais de 150 caracteres
- **THEN** o campo mantém o texto inteiro e mostra o erro do limite, sem salvar

#### Scenario: Sigla ou nome repetidos
- **WHEN** o backend recusa porque já existe um curso com a sigla "TIN" e a psicopedagoga digitou "tin"
- **THEN** o campo Sigla mostra "Já existe um curso com esta sigla. Use outra sigla e salve de novo." e o que foi digitado continua

#### Scenario: Reduzir séries abaixo de turma ativa
- **WHEN** o backend recusa a redução para 2 séries porque o curso tem turma ativa na 3ª série
- **THEN** o campo Número de séries mostra a mensagem do backend, que diz o que fazer

#### Scenario: Editar
- **WHEN** a psicopedagoga abre "Editar" de um curso
- **THEN** o formulário vem preenchido com os dados do curso e mostra quem criou e quando

#### Scenario: Curso já editado
- **WHEN** o curso foi alterado antes
- **THEN** o formulário mostra "Editado em" com a data em dd/mm/aaaa e o autor da última alteração (RG-15, RG-18)

#### Scenario: Edição salva
- **WHEN** a psicopedagoga salva a edição
- **THEN** aparece "Curso atualizado." e a tela volta para a lista com os filtros de antes

#### Scenario: Curso inexistente
- **WHEN** o link de edição aponta para um curso que não existe
- **THEN** a tela mostra o estado "não encontrado" de T26

### Requirement: Falha ao salvar e saída sem salvar
O formulário MUST manter o que foi digitado quando salvar falha, e SHALL pedir confirmação para sair com alterações não salvas (RG-29).

#### Scenario: Sem conexão ao salvar
- **WHEN** salvar falha por falta de conexão
- **THEN** o formulário mostra o aviso de T26 na própria tela, com o que foi digitado, sem trocar de tela

#### Scenario: Sair com alterações
- **WHEN** a psicopedagoga alterou um campo e escolhe "Voltar", um item do menu ou o Voltar do navegador
- **THEN** aparece "Você tem alterações não salvas. Se sair agora, elas serão perdidas." com "Continuar editando" e "Descartar alterações"

#### Scenario: Sair sem alterações
- **WHEN** a psicopedagoga não alterou nada e escolhe "Voltar"
- **THEN** a tela volta para a lista sem pedir confirmação

### Requirement: Volta para a lista com os filtros
A ida da lista para o formulário SHALL levar o endereço atual da lista, e a volta do formulário (Voltar, Cancelar ou depois de salvar a edição) MUST abrir a lista com a mesma busca, situação e página. Depois de salvar um cadastro, a volta é para a lista padrão, para o curso novo aparecer. Um endereço de retorno que não seja da lista de cursos MUST ser ignorado.

#### Scenario: Voltar mantém os filtros
- **WHEN** a lista está com busca "tec" e situação Todos e a psicopedagoga abre "Editar" e depois "Voltar"
- **THEN** a lista abre com busca "tec" e situação Todos

#### Scenario: Retorno de fora da tela
- **WHEN** o link do formulário traz um endereço de retorno de outro site ou de outra tela
- **THEN** a volta vai para "Cursos" sem filtros

#### Scenario: Formulário aberto direto
- **WHEN** a psicopedagoga abre `/courses/new` sem endereço de retorno
- **THEN** a volta vai para "Cursos" sem filtros

### Requirement: Trilha de navegação sem detalhe de curso
Como a T20 não tem página de detalhe, a trilha de navegação do formulário SHALL ir de "Cursos" direto para a página atual. A trilha MUST NOT ter link para um endereço de curso que não existe.

#### Scenario: Trilha na edição
- **WHEN** a psicopedagoga abre "Editar" de um curso
- **THEN** a trilha mostra "Cursos › Editar", e "Cursos" é o único link

#### Scenario: Trilha no cadastro
- **WHEN** a psicopedagoga abre "Cadastrar curso"
- **THEN** a trilha mostra "Cursos › Novo"

### Requirement: Inativar e reativar
"Inativar" SHALL pedir confirmação com "Inativar o curso {sigla}? Ele deixa de aparecer para novas turmas e o histórico é mantido." (RG-23). "Reativar" SHALL pedir confirmação no mesmo componente, sem tom destrutivo. Quando o backend recusa, a confirmação MUST continuar aberta e mostrar o motivo. No sucesso, a lista é atualizada e aparece "Curso inativado." ou "Curso reativado.".

#### Scenario: Inativar sem turmas ativas
- **WHEN** a psicopedagoga escolhe "Inativar" de um curso sem turmas ativas e confirma
- **THEN** a confirmação fecha, aparece "Curso inativado." e o curso sai da lista em Ativos

#### Scenario: Inativar com turmas ativas
- **WHEN** o backend recusa porque o curso tem turmas ativas
- **THEN** a confirmação continua aberta com "Este curso tem turmas ativas. Inative as turmas antes de inativar o curso."

#### Scenario: Desistir
- **WHEN** a psicopedagoga escolhe "Cancelar" na confirmação
- **THEN** nada muda e o foco volta para o botão que abriu a confirmação

#### Scenario: Reativar
- **WHEN** a psicopedagoga escolhe "Reativar" de um curso inativo e confirma
- **THEN** aparece "Curso reativado." e o curso passa a Ativo

#### Scenario: Último item da página
- **WHEN** a psicopedagoga inativa o único curso da última página
- **THEN** a lista oferece "Ir para a última página", sem dizer que não há cursos

### Requirement: Permissões
Só quem tem a permissão de ver cursos SHALL abrir a tela; os outros perfis veem "Acesso negado" (RG-13) sem que a tela peça dados ao backend. "Cadastrar curso" e "Editar" MUST aparecer só com a permissão de criar e de editar, e "Inativar" e "Reativar", só com a permissão de mudar a situação.

#### Scenario: Professor abre a tela
- **WHEN** um professor, um aluno ou um responsável abre `/courses`, `/courses/new` ou `/courses/{id}/edit`
- **THEN** aparece "Acesso negado" e a lista não é pedida ao backend

#### Scenario: Psicopedagoga
- **WHEN** a psicopedagoga abre "Cursos"
- **THEN** o menu tem "Cursos" e a tela mostra "Cadastrar curso", "Editar" e "Inativar" ou "Reativar"

#### Scenario: Ação recusada por permissão
- **WHEN** o backend devolve 403 numa ação
- **THEN** o aviso mostra "Você não tem acesso a esta tela." sem detalhe técnico

### Requirement: Teclado e celular
A lista, o formulário e as confirmações SHALL funcionar só com o teclado e numa tela de celular (RG-26), sem rolagem horizontal da página.

#### Scenario: Só teclado
- **WHEN** a psicopedagoga usa só Tab, Shift+Tab, Enter, Espaço, setas e Esc
- **THEN** consegue buscar, trocar a situação, paginar, cadastrar, editar, inativar e reativar, com o foco sempre visível

#### Scenario: Confirmação no celular
- **WHEN** a psicopedagoga escolhe "Inativar" numa tela de 360px
- **THEN** a confirmação abre como folha, com o foco em "Cancelar"
