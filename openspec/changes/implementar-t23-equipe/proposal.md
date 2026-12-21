## Why

Hoje só existe a primeira conta Psicopedagoga, criada na implantação (RG-27). Sem a T23, ela não cadastra o resto da equipe, e ninguém redefine a senha de uma psicopedagoga, porque a #44 entregou só a operação de redefinição, sem tela. Issue #54.

A T23 segue o padrão de cadastro da T20 Cursos (#45 no backend e #71 no frontend). A diferença é que a pessoa da equipe é uma conta de acesso, então a tela também cuida da senha provisória e das regras que protegem o acesso ao sistema: ninguém se inativa (RN-07) e sempre sobra uma psicopedagoga ativa (RN-06).

## What Changes

**Backend (`staff`)**

- Cria o módulo `staff`, sobre a tabela `users` já existente (perfil Psicopedagoga), sem tabela nova.
- Cria as rotas `/staff`: listar, consultar, cadastrar, editar, inativar e reativar. Também lista os cargos já usados, para a sugestão do campo Cargo.
- A listagem tem busca por nome ou e-mail, filtro Situação (Ativos, Inativos e Todos, padrão Ativos) e ordenação fixa por nome. Mostra 20 por página com o total e inclui a primeira conta (RN-05, RN-11, RG-19, RG-20).
- O cadastro valida nome, cargo, e-mail @ifpb.edu.br único e senha provisória pela RG-03. A pessoa nasce com o perfil Psicopedagoga e a situação "Aguardando primeiro acesso" (RN-02 a RN-04). A senha provisória volta uma única vez na resposta, sem cache.
- A edição muda nome, cargo e e-mail e registra "Editado em" e o autor (RG-15).
- A inativação recusa a própria conta (RN-07) e a última psicopedagoga ativa (RN-06), também quando duas inativações chegam ao mesmo tempo. Ela também encerra as sessões da pessoa (RG-05).
- A reativação devolve o acesso.
- Passa a gravar a auditoria (`created_by`, `updated_at`, `updated_by`) da conta, que a tabela já tem e a entidade `User` não usava.
- A redefinição de senha continua sendo a da #44 (`POST /users/{id}/password-reset`), que já recusa a própria conta. Ela passa a travar as contas Ativas e o alvo na mesma ordem da inativação, e recusa quando quem pede não está mais Ativo. Assim não desfaz uma inativação ou edição feita ao mesmo tempo, e a equipe nunca fica sem pessoa Ativa (RN-06). A rota, o contrato e as mensagens existentes não mudam.
- A lista ordena por nome sem acento e sem caixa (RN-11).

**Frontend (`staff`)**

- Gera o client do Orval com as operações de equipe.
- Cria a feature `staff` e as rotas `/staff`, `/staff/new` e `/staff/[id]/edit`, copiando a estrutura da T20 Cursos e usando só o kit da #46 e as peças de `shared` da #71.
- Lista com nome, cargo, e-mail e situação (Aguardando primeiro acesso, Ativo ou Inativo), em cartões no celular.
- Formulário com nome, cargo (texto livre com sugestão dos cargos já usados), e-mail e senha provisória (só no cadastro), mostrando os erros de campo do backend.
- Mostra a senha provisória uma única vez depois de cadastrar e de redefinir, com a opção de copiar. Ela não fica no endereço, nem no navegador, nem em cache.
- "Redefinir senha" e "Inativar" não aparecem na linha da própria pessoa. Se o backend recusar mesmo assim, o motivo aparece na confirmação.
- Liga o item "Equipe" do menu e marca que a seção não tem página de detalhe.

## Não-objetivos

- Contagem e cancelamento de eventos futuros na inativação, e o campo de motivo (RN-10 e RN-12). Entram na fase 2, com T13 e T14. Nesta fase, a inativação pede só a confirmação simples.
- Troca da própria senha (T04 Minha conta) e "Esqueci a senha" por e-mail (fase 5).
- Redefinição feita pela equipe que opera o sistema quando só existe uma conta ativa (RG-32). Isso é um procedimento de operação, fora da tela.
- Excluir pessoa da equipe (RG-14).
- Cadastro de professores (T21), alunos e responsáveis.
- Mudar o comportamento dos componentes do kit. Se faltar algo, o ajuste vai para `shared`, sem nada de equipe.
- Mudar a rota, o contrato ou as mensagens da redefinição de senha da #44. Só as regras de concorrência mudam.

## Capabilities

### New Capabilities

- `gestao-equipe`: backend da equipe: listar, consultar, cadastrar, editar, inativar e reativar contas com o perfil Psicopedagoga, com RN-02 a RN-07, RN-09 e RN-11.
- `tela-equipe`: tela T23 no frontend: lista, filtros no link, cadastro, edição, senha provisória exibida uma vez, redefinição de senha, inativação, reativação, estados da tela e permissões.

### Modified Capabilities

- `gestao-credenciais`: a redefinição de senha por terceiro passa a travar as contas Ativas e o alvo, e recusa quando quem pede não está mais Ativo.

`lista-paginada`, `formulario-padrao`, `confirmacao-acao` e `aviso-temporario` são usadas como estão.

## Impact

- `backend/src/main/java/br/edu/ifpb/psif/staff`: módulo novo (domínio, aplicação, web).
- `backend/src/main/java/br/edu/ifpb/psif/users/domain/User.java`: passa a estender `AuditedEntity` e ganha os métodos de edição, inativação e reativação. Não muda o comportamento de login nem de sessão.
- `backend/.../users/application/SessionRevoker.java` e `auth/infrastructure/SessionServiceSessionRevoker.java`: método novo para encerrar as sessões com o motivo "acesso desativado". O método da #44 não muda.
- `backend/.../users/application/CredentialService.java` e `users/domain/UserRepository.java`: a redefinição trava as contas Ativas (`lockActivePsychopedagogues`, que saiu do `StaffRepository`) e o alvo (`findByIdForUpdate`).
- `frontend/src/shared`: nenhuma peça nova. A tela usa `Combobox`, `TemporaryPasswordField`, `TemporaryPasswordReveal` e `temporaryPasswordSchema` do kit da #46.
- Banco: sem migração. As colunas e os índices (`uk_users_email` sem caixa) já existem.
- OpenAPI: tag nova "Equipe", com as operações de `/staff`.
- `frontend/src/generated/api`: client e schemas de equipe gerados pelo Orval.
- `frontend/src/features/staff` e `frontend/src/app/(admin)/staff`: feature e rotas novas.
- `frontend/src/config/navigation.config.ts`: "Equipe" disponível, com `hasDetailPage: false`.
- Depende da #71 (peças de `shared`). A branch parte da `71-implementar-tela-da-t20-cursos`, e o PR entra depois do PR da #71.
