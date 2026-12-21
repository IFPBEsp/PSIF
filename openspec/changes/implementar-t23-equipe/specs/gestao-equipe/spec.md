# Spec Delta

## Purpose

Define o backend da tela T23 Equipe na fase 1: listar, consultar, cadastrar, editar, inativar e reativar as contas com o perfil Psicopedagoga, garantindo que a equipe nunca fique sem uma pessoa ativa e que ninguém tire o próprio acesso.

## ADDED Requirements

### Requirement: Listagem da equipe
A listagem SHALL devolver, de cada conta com o perfil Psicopedagoga, id, nome, cargo, e-mail, situação e os dados de auditoria. O filtro Situação tem padrão Ativos. A lista é ordenada pelo nome, de A a Z, e tem busca por nome ou e-mail (RN-11, RG-20). O nome crescente MUST ser a única ordenação aceita. Contas com outros perfis MUST NOT aparecer. A primeira conta, criada na implantação, MUST aparecer (RN-05).

#### Scenario: Listagem padrão
- **WHEN** a psicopedagoga lista a equipe sem parâmetros
- **THEN** aparecem as contas Ativas e as que aguardam o primeiro acesso, pelo nome de A a Z, com 20 por página e o total

#### Scenario: Primeira conta na lista
- **WHEN** a psicopedagoga lista a equipe
- **THEN** a conta criada na implantação aparece como qualquer outra pessoa da equipe

#### Scenario: Só o perfil Psicopedagoga
- **WHEN** existem contas de professor, aluno e responsável
- **THEN** nenhuma delas aparece na listagem, em nenhum filtro

#### Scenario: Busca por parte do e-mail
- **WHEN** a busca é "assistente@"
- **THEN** aparece a pessoa com esse trecho no e-mail

#### Scenario: Busca por nome sem acento
- **WHEN** a busca é "monica" e existe "Mônica Souza"
- **THEN** "Mônica Souza" aparece

#### Scenario: Filtro Inativos
- **WHEN** `status` é `INATIVOS`
- **THEN** aparecem só as contas Inativas; sem nenhuma, a resposta traz `content` vazio e `totalElements` 0

#### Scenario: Nome com acento ou minúscula
- **WHEN** a equipe tem "Zélia", "Érica", "ana" e "Bruno"
- **THEN** a ordem é "ana", "Bruno", "Érica", "Zélia"

#### Scenario: Outra ordenação
- **WHEN** `sort` pede ordenar pelo e-mail ou pelo nome decrescente
- **THEN** a resposta é 400 e indica o campo `sort`

### Requirement: Consulta de uma pessoa da equipe
A consulta SHALL devolver os mesmos dados da listagem para o id informado, e nunca a senha nem o hash dela.

#### Scenario: Pessoa existente
- **WHEN** a psicopedagoga consulta o id de uma pessoa da equipe
- **THEN** recebe nome, cargo, e-mail, situação, "Criado em" com autor e, se houver, "Editado em" com autor

#### Scenario: Id de outro perfil ou inexistente
- **WHEN** o id não existe ou é de um professor, aluno ou responsável
- **THEN** a resposta é 404 "Pessoa não encontrada."

### Requirement: Sugestão de cargos
O backend SHALL devolver os cargos já usados por pessoas da equipe, sem repetição e em ordem alfabética, para a sugestão do campo Cargo. O cargo continua sendo texto livre (7.1.1 do PRD).

#### Scenario: Cargos usados
- **WHEN** a equipe tem "Psicopedagoga" duas vezes e "Assistente estudantil" uma vez
- **THEN** a resposta é `["Assistente estudantil", "Psicopedagoga"]`

### Requirement: Cadastro de pessoa da equipe
O cadastro SHALL criar a conta com o perfil Psicopedagoga e a situação "Aguardando primeiro acesso", com nome, cargo, e-mail @ifpb.edu.br único no sistema e senha provisória pela RG-03 (RN-02 a RN-04). A senha MUST ser gravada só como hash forte. A senha provisória MUST voltar uma única vez na resposta do cadastro, sem cache, e nenhuma consulta posterior a devolve.

#### Scenario: Cadastro válido
- **WHEN** a psicopedagoga envia nome, cargo, e-mail @ifpb.edu.br novo e senha "provisoria1"
- **THEN** a resposta é 201 com a pessoa em "Aguardando primeiro acesso", o perfil Psicopedagoga, `createdBy` igual a quem cadastrou e a senha provisória, com `Cache-Control: no-store`

#### Scenario: Cargo não muda as permissões
- **WHEN** a pessoa cadastrada com o cargo "Assistente estudantil" entra no sistema
- **THEN** ela tem as mesmas permissões de quem tem o cargo "Psicopedagoga" (RN-03)

#### Scenario: Senha não volta na consulta
- **WHEN** a pessoa cadastrada é consultada ou listada depois
- **THEN** a resposta não tem senha nem hash

#### Scenario: Campo obrigatório vazio
- **WHEN** nome, cargo, e-mail ou senha estão vazios ou só com espaços
- **THEN** a resposta é 400 com o campo e a mensagem "Preencha o campo {campo} para salvar a pessoa."

#### Scenario: E-mail fora do domínio
- **WHEN** o e-mail é "pessoa@gmail.com" ou "pessoa@academico.ifpb.edu.br"
- **THEN** a resposta é 400 no campo `email` com "Use um e-mail institucional com o domínio @ifpb.edu.br."

#### Scenario: E-mail já usado por qualquer conta
- **WHEN** o e-mail já é de outra conta do sistema, de qualquer perfil, mesmo com outra caixa
- **THEN** a resposta é 409 no campo `email` com "Já existe uma conta com este e-mail. Use outro e-mail e salve de novo."

#### Scenario: E-mail repetido ao mesmo tempo
- **WHEN** duas requisições cadastram o mesmo e-mail ao mesmo tempo
- **THEN** uma cria a conta e a outra recebe 409 no campo `email`, nunca 500

#### Scenario: Senha fora da regra
- **WHEN** a senha tem menos de 8 caracteres, ou não tem letras e números
- **THEN** a resposta é 400 no campo `password` com "A senha deve ter no mínimo 8 caracteres, com letras e números. Corrija e salve de novo."

### Requirement: Edição de pessoa da equipe
A edição SHALL mudar nome, cargo e e-mail com as mesmas validações do cadastro, sem mudar a situação, a senha nem o perfil, e SHALL registrar "Editado em" e o autor (RG-15).

#### Scenario: Edição válida
- **WHEN** a psicopedagoga muda o cargo de uma pessoa
- **THEN** a resposta traz o cargo novo, a mesma situação, `updatedAt` e `updatedBy` com quem editou, e a criação inalterada

#### Scenario: Manter o próprio e-mail
- **WHEN** a edição mantém o e-mail da própria pessoa editada
- **THEN** o sistema salva sem acusar e-mail repetido

#### Scenario: E-mail de outra conta
- **WHEN** a edição usa o e-mail de outra conta
- **THEN** a resposta é 409 no campo `email`

#### Scenario: Pessoa inexistente
- **WHEN** o id não existe ou é de outro perfil
- **THEN** a resposta é 404

### Requirement: Inativação de pessoa da equipe
A inativação SHALL passar a pessoa para Inativo, encerrar as sessões dela e registrar o autor (RN-09, RG-05). Quem pede MUST NOT inativar a própria conta (RN-07). A equipe MUST manter pelo menos uma pessoa Ativa com o perfil, também quando duas inativações chegam ao mesmo tempo (RN-06). Repetir a inativação não muda nada. Nesta fase não há contagem nem cancelamento de eventos (RN-10 e RN-12 ficam para a fase 2).

#### Scenario: Inativar outra pessoa
- **WHEN** há outra pessoa Ativa e a psicopedagoga inativa uma pessoa que não é ela
- **THEN** a pessoa passa a Inativo, com `updatedBy` de quem inativou, e o que ela registrou é mantido

#### Scenario: Pessoa inativada perde o acesso
- **WHEN** a pessoa inativada estava com o sistema aberto e faz a próxima ação
- **THEN** a sessão dela não vale mais e ela não consegue entrar de novo (RG-05)

#### Scenario: Inativar a si mesma
- **WHEN** a psicopedagoga pede para inativar a própria conta
- **THEN** a resposta é 422 sem campo, com "Você não pode inativar a própria conta. Peça a outra pessoa da equipe.", e nada muda

#### Scenario: Última pessoa ativa
- **WHEN** a pessoa a inativar é a única Ativa com o perfil
- **THEN** a resposta é 422 sem campo, com "Esta é a última pessoa ativa com o perfil Psicopedagoga. Garanta outra pessoa ativa antes de inativar esta.", e nada muda

#### Scenario: Duas inativações ao mesmo tempo
- **WHEN** só existem as pessoas Ativas A e B, e ao mesmo tempo A inativa B e B inativa A
- **THEN** só uma inativação acontece, a outra recebe 422 de última pessoa ativa, e sobra uma pessoa Ativa

#### Scenario: Inativar quem já está Inativo
- **WHEN** a pessoa já está Inativa
- **THEN** a resposta é 200 com a pessoa Inativa, sem nova auditoria

### Requirement: Reativação de pessoa da equipe
A reativação SHALL devolver o acesso à pessoa Inativa. Ela volta para Ativo se já tinha concluído o primeiro acesso, ou para "Aguardando primeiro acesso" se não tinha. Repetir a reativação não muda nada.

#### Scenario: Reativar quem já tinha entrado
- **WHEN** a pessoa Inativa já tinha concluído o primeiro acesso
- **THEN** ela volta para Ativo e consegue entrar com a senha que tinha

#### Scenario: Reativar quem nunca entrou
- **WHEN** a pessoa Inativa nunca concluiu o primeiro acesso
- **THEN** ela volta para "Aguardando primeiro acesso"

#### Scenario: Reativar quem não está Inativo
- **WHEN** a pessoa já está Ativa ou aguardando o primeiro acesso
- **THEN** a resposta é 200 sem mudança

### Requirement: Permissões da equipe
Cada operação SHALL exigir a sua permissão: `STAFF_VIEW` para listar, consultar e sugerir cargos; `STAFF_CREATE` para cadastrar; `STAFF_UPDATE` para editar; e `STAFF_CHANGE_STATUS` para inativar e reativar. Professor, aluno e responsável MUST receber 403 em todas.

#### Scenario: Psicopedagoga
- **WHEN** uma psicopedagoga chama qualquer operação da equipe
- **THEN** a operação é autorizada

#### Scenario: Outros perfis
- **WHEN** um professor, um aluno ou um responsável chama qualquer operação da equipe
- **THEN** a resposta é 403 e nada muda
