## ADDED Requirements

### Requirement: Versão impressa padrão
Toda impressão SHALL ter o nome do campus, o nome do sistema e a data de impressão em dd/mm/aaaa, e a marcação "Documento confidencial" quando o documento pedir (`RG-30`). A versão impressa MUST servir a qualquer documento, sem regra de uma tela.

#### Scenario: Ficha do aluno
- **WHEN** a psicopedagoga imprime a ficha
- **THEN** ela traz o cabeçalho do aluno e os dados pessoais e escolares, leva "Documento confidencial" e não traz dados de saúde

#### Scenario: Tema escuro
- **WHEN** a psicopedagoga imprime com o tema escuro ligado
- **THEN** a ficha sai com texto escuro em fundo branco

### Requirement: Registro da impressão
O sistema SHALL registrar quem imprimiu, quando e o quê antes de abrir a impressão (`RN-14`). Só quem tem a permissão de imprimir a ficha MUST conseguir registrar.

#### Scenario: Impressão registrada
- **WHEN** a psicopedagoga escolhe "Imprimir ficha"
- **THEN** a impressão fica registrada e a janela de impressão abre

#### Scenario: Falha no registro
- **WHEN** o registro falha
- **THEN** a janela de impressão não abre e a tela diz o que aconteceu e o que fazer

#### Scenario: Perfil sem permissão
- **WHEN** o professor, o aluno ou o responsável tenta registrar uma impressão
- **THEN** o sistema responde "Acesso negado" e não registra nada

#### Scenario: Clique repetido
- **WHEN** a psicopedagoga clica duas vezes seguidas em "Imprimir ficha"
- **THEN** só uma impressão é registrada
