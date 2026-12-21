# Spec Delta

## Purpose

Define a tela T23 Equipe no frontend, na fase 1: a psicopedagoga lista, cadastra, edita, redefine a senha, inativa e reativa as pessoas da equipe, com a senha provisória exibida uma única vez. A estrutura segue a T20 Cursos e usa só o kit de lista e formulário.

## ADDED Requirements

### Requirement: Lista da equipe
A tela SHALL mostrar nome, cargo, e-mail e situação de cada pessoa da equipe, inclusive a primeira conta (RN-05). A situação aparece como Aguardando primeiro acesso, Ativo ou Inativo. A lista tem 20 por página com o total (RG-19), começa no filtro Situação Ativos e fica ordenada pelo nome, de A a Z, sem outra ordenação (RN-11). Em tela estreita, cada pessoa aparece num cartão com os mesmos dados e ações.

#### Scenario: Abrir a tela
- **WHEN** a psicopedagoga abre "Equipe"
- **THEN** vê as pessoas Ativas e as que aguardam o primeiro acesso, pelo nome de A a Z, com o total de resultados

#### Scenario: Mais de 20 pessoas
- **WHEN** a equipe tem 25 pessoas Ativas
- **THEN** a primeira página mostra 20, a segunda mostra 5, e o total é 25

#### Scenario: Abrir a edição pelo nome
- **WHEN** a psicopedagoga clica ou toca no nome de uma pessoa na tabela ou no cartão
- **THEN** a edição dessa pessoa abre, e voltar retorna à lista com os mesmos filtros

#### Scenario: Pessoa inativa na lista
- **WHEN** o filtro é Todos e há uma pessoa Inativa
- **THEN** a linha dela aparece atenuada, com a situação Inativo

#### Scenario: Celular
- **WHEN** a tela tem largura de celular
- **THEN** a lista vira cartões, sem rolagem horizontal da página

### Requirement: Busca e filtros no link
A busca por nome ou e-mail e o filtro Situação (Ativos, Inativos e Todos) SHALL ficar no endereço, junto com a página. Os filtros ativos ficam visíveis e podem ser limpos de uma vez (RG-20, RG-21).

#### Scenario: Busca por parte do e-mail
- **WHEN** a psicopedagoga digita parte de um e-mail na busca
- **THEN** a lista mostra a pessoa com esse e-mail, e o endereço passa a ter a busca

#### Scenario: Link copiado
- **WHEN** a psicopedagoga copia o endereço com busca, filtro e página e o abre em outra aba
- **THEN** a mesma lista aparece

#### Scenario: Inativos sem nenhuma pessoa inativa
- **WHEN** o filtro é Inativos e não há pessoa inativa
- **THEN** aparece "Nenhuma pessoa encontrada com estes filtros." com a opção de limpar os filtros

#### Scenario: Voltar do formulário
- **WHEN** a psicopedagoga abre o formulário a partir de uma lista filtrada e volta, cancela ou salva uma edição
- **THEN** a lista volta com os mesmos filtros e a mesma página

#### Scenario: Cadastro a partir de uma lista filtrada
- **WHEN** a lista está em Inativos ou com uma busca que não combina com a pessoa nova, e a psicopedagoga cadastra uma pessoa
- **THEN** depois de fechar a senha provisória, a tela volta para a lista padrão, sem filtros, e a pessoa nova aparece

### Requirement: Cadastro de pessoa
O cadastro SHALL pedir nome, cargo, e-mail institucional e senha provisória, todos obrigatórios. O cargo é texto livre e sugere os cargos já usados. Os erros de validação e os erros de campo do backend aparecem no próprio campo (RN-02 a RN-04). Os campos MUST NOT cortar o texto digitado ou colado: o limite de tamanho aparece como erro no campo. Ao salvar, a tela mostra a senha provisória uma única vez e depois volta para a lista padrão, sem filtros, onde a pessoa nova aparece.

#### Scenario: Cadastro válido
- **WHEN** a psicopedagoga preenche nome, cargo, e-mail @ifpb.edu.br novo e senha válida e escolhe "Salvar"
- **THEN** a tela mostra "Pessoa cadastrada. Repasse a senha provisória: ela aparece só desta vez." com a senha e a opção de copiar

#### Scenario: Fechar a senha provisória
- **WHEN** a psicopedagoga fecha a janela da senha provisória
- **THEN** a tela volta para a lista padrão, a pessoa aparece em "Aguardando primeiro acesso", e a senha não aparece mais em lugar nenhum, nem ao voltar pelo navegador

#### Scenario: Sugestão de cargo
- **WHEN** a psicopedagoga começa a digitar o cargo
- **THEN** a tela sugere os cargos já usados, como "Psicopedagoga" e "Assistente estudantil", e aceita um cargo novo

#### Scenario: Campo vazio
- **WHEN** nome, cargo, e-mail ou senha estão vazios e a psicopedagoga sai do campo ou tenta salvar
- **THEN** o campo mostra "Preencha o campo {campo} para salvar a pessoa." e nada é salvo

#### Scenario: E-mail fora do domínio ou repetido
- **WHEN** o e-mail não usa @ifpb.edu.br, ou já é de outra conta
- **THEN** o campo E-mail mostra a mensagem da seção 9 do PRD e nada é salvo

#### Scenario: Senha fora da regra
- **WHEN** a senha tem menos de 8 caracteres, ou não tem letras e números
- **THEN** o campo Senha provisória mostra "A senha deve ter no mínimo 8 caracteres, com letras e números. Corrija e salve de novo."

### Requirement: Edição de pessoa
A edição SHALL permitir mudar nome, cargo e e-mail, sem o campo de senha, e mostrar "Criado em" e, se houver, "Editado em", com data em dd/mm/aaaa e o autor (RG-15, RG-18). Depois de salvar, volta para a lista com "Pessoa atualizada.".

#### Scenario: Editar o cargo
- **WHEN** a psicopedagoga muda o cargo e salva
- **THEN** a lista mostra o cargo novo, e o formulário da pessoa passa a mostrar "Editado em" com a data e o autor

#### Scenario: Pessoa inexistente
- **WHEN** o endereço de edição tem um id que não existe
- **THEN** a tela mostra o estado "Não encontrado" da T26, também para id inválido ou de outro perfil

### Requirement: Formulário seguro contra perda de dados
O formulário SHALL pedir confirmação antes de sair com alterações não salvas e SHALL manter o que foi digitado quando o salvamento falha (RG-29). Falha de conexão ou erro inesperado aparece na própria tela, com o aviso da T26.

#### Scenario: Sair com alterações
- **WHEN** a psicopedagoga alterou um campo e escolhe Voltar, Cancelar ou um item do menu
- **THEN** a tela pede confirmação com "Você tem alterações não salvas. Se sair agora, elas serão perdidas."

#### Scenario: Falha ao salvar
- **WHEN** o salvamento falha por conexão ou erro inesperado
- **THEN** o formulário continua aberto com o que foi digitado e mostra o aviso da T26

### Requirement: Redefinição de senha de outra pessoa
A ação "Redefinir senha" SHALL pedir confirmação com "Redefinir a senha de {pessoa}? A senha atual deixa de valer e ela precisa trocar a nova senha no próximo acesso." e, ao confirmar, mostrar a nova senha provisória uma única vez (RN-08). A ação MUST NOT aparecer na linha da própria pessoa logada nem na de uma pessoa Inativa.

#### Scenario: Redefinir a senha de outra pessoa
- **WHEN** a psicopedagoga escolhe "Redefinir senha" de outra pessoa e confirma
- **THEN** a tela mostra "Senha redefinida. Repasse a nova senha provisória: ela aparece só desta vez." com a senha, e a pessoa passa a "Aguardando primeiro acesso" na lista

#### Scenario: Própria linha
- **WHEN** a psicopedagoga olha a linha da própria conta
- **THEN** não há "Redefinir senha" nem "Inativar" nela

#### Scenario: Backend recusa
- **WHEN** o backend recusa a redefinição, por exemplo porque a pessoa foi inativada em outra aba
- **THEN** a confirmação continua aberta e mostra o motivo, sem senha nenhuma

### Requirement: Inativação e reativação
"Inativar" SHALL pedir confirmação com "Inativar {pessoa}? Ela perde o acesso ao sistema e tudo o que registrou é mantido." "Reativar" também SHALL pedir confirmação. Quando o backend recusa (RN-06, RN-07), a confirmação continua aberta e mostra o motivo. Depois de uma ação concluída, a lista se atualiza com o aviso de sucesso.

#### Scenario: Inativar outra pessoa
- **WHEN** a psicopedagoga escolhe "Inativar" de outra pessoa e confirma
- **THEN** aparece "Pessoa inativada.", e a pessoa sai do filtro Ativos e aparece em Inativos

#### Scenario: Última pessoa ativa
- **WHEN** o backend recusa porque a pessoa é a última ativa com o perfil
- **THEN** a confirmação mostra "Esta é a última pessoa ativa com o perfil Psicopedagoga. Garanta outra pessoa ativa antes de inativar esta."

#### Scenario: Reativar
- **WHEN** a psicopedagoga escolhe "Reativar" de uma pessoa Inativa e confirma
- **THEN** aparece "Pessoa reativada.", e a pessoa volta a ter acesso

### Requirement: Estados e permissões da tela
A tela SHALL ter os estados de carregando (RG-33), vazio sem registro com "Cadastrar pessoa", vazio por filtro, sem permissão e erro, de T26. Só a psicopedagoga acessa a tela, e cada ação só aparece para quem tem a permissão dela.

#### Scenario: Outro perfil abre a tela
- **WHEN** um professor, um aluno ou um responsável abre `/staff`, `/staff/new` ou a edição
- **THEN** a tela mostra "Acesso negado" sem buscar dados da equipe

#### Scenario: Carregando
- **WHEN** a tela ainda está carregando
- **THEN** mostra o título e a forma da lista, sem dados, com o aviso de carregamento

#### Scenario: Menu e trilha
- **WHEN** a psicopedagoga está logada
- **THEN** o menu mostra "Equipe", e a trilha da edição é "Equipe › Editar", sem um passo de detalhe
