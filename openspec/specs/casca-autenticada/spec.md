# casca-autenticada Specification

## Purpose
Define o layout das telas autenticadas: menu por perfil e por entrega, acesso por rota, topo com sino e menu do usuário, e gaveta no celular.

## Requirements
### Requirement: Menu por perfil e por entrega
O menu SHALL mostrar só os itens da seção 8 do índice que pertencem ao perfil do usuário, que a permissão dele permite e cuja tela já foi entregue.

#### Scenario: Menu de cada perfil com todas as telas da fase 1 entregues
- **WHEN** as telas da fase 1 estão entregues e um usuário entra
- **THEN** a Psicopedagoga vê Início, Alunos, Turmas, Professores, Dificuldades, Cursos e Equipe; o Professor vê Início, Alunos e Turmas; o Aluno vê Início e Meu perfil; o Responsável vê Início e Perfil do aluno

#### Scenario: Tela ainda não entregue
- **WHEN** o item de menu aponta para uma tela que ainda não foi entregue
- **THEN** o item não aparece para nenhum perfil

#### Scenario: Notificações fora do menu
- **WHEN** qualquer perfil vê o menu
- **THEN** Notificações não aparece como item de menu, porque fica no sino do topo
### Requirement: Acesso por rota
A casca SHALL decidir o acesso de cada rota pelo perfil e pela permissão, incluindo as sub-rotas de criar, ver e editar, e SHALL mostrar "Acesso negado" dentro do layout quando o perfil não usa a tela.

#### Scenario: Endereço de tela que o perfil não usa
- **WHEN** o Professor abre pelo endereço `/courses/new`
- **THEN** a casca mostra "Acesso negado" com o menu e o topo

#### Scenario: Navegação sem recarregar a página
- **WHEN** o Aluno vê "Acesso negado" e escolhe "Voltar ao Início"
- **THEN** o Início aparece, sem precisar recarregar

#### Scenario: Endereço que não existe
- **WHEN** um usuário logado abre um endereço que não existe
- **THEN** a casca mostra "Não encontrado" dentro do layout normal

#### Scenario: Rota sem regra
- **WHEN** um usuário logado abre o Início ou outra rota sem regra de acesso
- **THEN** a casca mostra a tela
### Requirement: Topo com sino e menu do usuário
O topo SHALL ter o lugar do sino de notificações e o menu do usuário com Minha conta, quando a tela existir, Aparência e Sair. Ajuda MUST NOT aparecer antes da fase 5.

#### Scenario: Menu do usuário
- **WHEN** o usuário abre o menu do usuário
- **THEN** vê o nome e o perfil, Aparência e Sair

#### Scenario: Minha conta ainda não entregue
- **WHEN** a tela Minha conta ainda não foi entregue
- **THEN** o item Minha conta não aparece no menu do usuário

#### Scenario: Menu do usuário no toque
- **WHEN** o usuário abre o menu do usuário numa tela de toque
- **THEN** o menu abre como folha

#### Scenario: Sair
- **WHEN** o usuário escolhe Sair
- **THEN** a sessão é encerrada e o login aparece
### Requirement: Gaveta no celular e teclado
Na tela estreita, o menu SHALL virar gaveta aberta pelo ☰ à direita do topo, e a casca SHALL funcionar só com o teclado.

#### Scenario: Abrir e fechar a gaveta pelo teclado
- **WHEN** o usuário abre a gaveta pelo ☰ com o teclado e depois aperta Esc
- **THEN** o foco vai para o item ativo ao abrir e volta para o ☰ ao fechar

#### Scenario: Navegar pela gaveta
- **WHEN** o usuário escolhe um item na gaveta
- **THEN** a gaveta fecha e a tela do item abre

#### Scenario: Pular para o conteúdo
- **WHEN** o usuário usa o link "Pular para o conteúdo"
- **THEN** o foco vai para a área principal, que é o único `main` da página, com o topo fora dela
