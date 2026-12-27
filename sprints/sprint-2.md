# Sprint 2 — 24 a 27 de Dezembro de 2026

> **Objectivo da Sprint:** Implementar utilizadores, estrutura escolar, turmas e alunos com acesso por perfil.

**Equipa**

| Pessoa | Papel | Nome |
|---|---|---|
| A | Scrum Master | Baptista Coelho Leandro Francisco|
| B | Developer | Frederico Dorivaldo Epalanga Bernardo |
| C | Developer | João Bundo Dos Santos Gonga |
| D | Product Owner | Milonga Vitória Gomes Graciano |

## 1. Planeamento da Sprint — 24 de Dezembro

### Issues seleccionadas e distribuição do trabalho

| Pessoa | Issue | Tipo | Prazo |
|---|---|---|---|
| A — Scrum Master | Registar e listar utilizadores | CÓDIGO | 24–25 Dez. |
| A — Scrum Master | Associar cada coordenador a um turno | CÓDIGO | 26–27 Dez. |
| B — Developer | Modelo de dados (ER): versão final | DOCUMENTAÇÃO | 24–25 Dez. |
| B — Developer | Gerir cursos e classes | CÓDIGO | 24–25 Dez. |
| B — Developer | Gerir as turmas do meu turno | CÓDIGO | 26–27 Dez. |
| C — Developer | Registo da Sprint 2 (`sprints/sprint-2.md`) | DOCUMENTAÇÃO | 24–27 Dez. |
| C — Developer | Plano de testes manuais | DOCUMENTAÇÃO | 24–27 Dez. |
| C — Developer | Gerir alunos | CÓDIGO | 24–25 Dez. |
| C — Developer | Página de lista e formulário de aluno | CÓDIGO | 26–27 Dez. |
| D — Product Owner | Pesquisar e filtrar as listas | CÓDIGO | 24–25 Dez. |
| D — Product Owner | Diagrama de classes (opcional) | DOCUMENTAÇÃO | 26–27 Dez. |
| D — Product Owner | Confirmar antes de operações irreversíveis | CÓDIGO | 26–27 Dez. |

### Dependências e regras relevantes

- O filtro por turno nas turmas e nos alunos depende da conclusão da issue de A «Associar cada coordenador a um turno», prevista para 27 de Dezembro. Até essa dependência estar concluída, o plano prevê a utilização de dois coordenadores de teste.
- Não estão previstos testes JUnit; os testes são manuais.
- A Sprint decorre de 24 a 27 de Dezembro. O registo deve ser actualizado no próprio dia e submetido por Pull Request.

## 2. Reuniões diárias

Registar em cada dia, por membro, três pontos: **Ontem**, **Hoje** e **Impedimentos**. Não preencher actividades ou resultados sem confirmação.

### 24 de Dezembro
*(o planeamento substitui a reunião diária)*

### 25 de Dezembro
- **A:** Ontem: Dirigi a reunião de planeamento na abertura da sprint · Hoje: Revisei as tarefas da sprint 2, analisando prioridades para poder começar
- **B:** Ontem: Participei da reunião de planeamento na abertura da sprint · Hoje: Dei uma revisão nas tarefas da sprint analisando o tem por se fazer.
- **C:** Ontem: participei do planeamento. Hoje: implementação da funcionalidade de gestão de alunos, incluindo registo, listagem, edição e desactivação, integração com a API e preparação dos casos de teste manuais. Impedimentos: ausência de dados nas tabelas de referência da base de dados e inexistência do endpoint /api/turmas.
- **D:** Ontem: Participei da reunião de planeamento na abertura da sprint · Hoje: Criei as tabelas reutilizáveis com filtros de pesquisa e as funções de acessibilidade que permitem usar as tabelas com teclado foram incluídas · Impedimentos: Nenhum.

### 26 de Dezembro
- **A:**  Ontem: Revisei as tarefas da sprint 2, analisando prioridades para poder começar · Hoje: Fiz a issue 45: Registar e listar utilizadores. Impedimentos: 
- **B:** Não apresentado.
- **C:** Ontem: trabalhei na gestão de alunos. Hoje: Elaborei o plano de testes manuais. Impedimentos: Falta de alguns filtros e ficheiros a testar.
- **D:** Ontem:Criei as tabelas reutilizáveis com filtros de pesquisa e as funções de acessibilidade que permitem usar as tabelas com teclado foram incluídas. Hoje:comecei o diagrama de classes. Impedimentos: Nenhum.

### 27 de Dezembro
- **A:** Ontem: Fiz a issue 45: Registar e listar utilizadores. Hoje: Fiz a issue 46: Associar cada coordenador a um turno. Impedimentos: Nenhum.
- **B:** Ontem: [Dei Inicío ao modelo de dados ER] · Hoje: Elaborei o modelo final de dados ER e criei o código para gerir cursos, classes e turmas do meu turno. Impedimentos: Nenhum.
- **C:** Ontem: Elaborei o plano de testes manuais. Hoje: implementei, na página de alunos, a validação com mensagens junto aos campos, a confirmação antes de desactivar e a ligação à tabela reutilizável. Impedimentos: Falta o `/api/turmas` para registar alunos pela aplicação.
- **D:** Ontem: Dei inicio ao diagrama de classes. Hoje: Terminei o diagrama de classes e criei uma modal reutilizável com mensagens claras. Impedimentos: Nenhum.

## 3. Revisão da Sprint (27 de Dezembro)

**Objectivo atingido?** Parcialmente. Utilizadores e alunos foram entregues; a estrutura escolar e as turmas ainda não estão na `main`.

**O que ficou concluído (integrado na `main`):**
- #44 Registo da Sprint 2
- #45 Registar e listar utilizadores ([#76](https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/76))
- #47 Modelo de dados (ER): versão final ([#78](https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/78), [#82](https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/82))
- #50 Plano de testes manuais ([#77](https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/77))
- #51 Gerir alunos ([#75](https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/75))
- #54 Diagrama de classes ([#80](https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/80))

**O que não ficou concluído ou ficou parcial** (as issues estão fechadas no GitHub, mas falta):
- #46 Associar coordenador a um turno ([#79](https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/79)): o filtro por turno ainda não se aplica às turmas, que não existem.
- #48 Gerir cursos e classes: o código não está na `main`.
- #49 Gerir as turmas do meu turno: o código não está na `main`.
- #52 Página de lista e formulário de aluno ([#81](https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/81)): faltam os testes no telemóvel e só com o teclado.
- #53 Pesquisar e filtrar as listas ([#74](https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/74)): a tabela só está aplicada na página de alunos.
- #55 Confirmar antes de operações irreversíveis ([#83](https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/83)): o modal só está ligado à página de alunos.

**Demonstração:** Ainda não houve demonstração.

**Alterações à lista do produto:** Nenhuma. O grupo deve decidir se o que falta passa para a Sprint 3.

## 4. Retrospectiva — 27 de Dezembro

- **O que correu bem:** Cumprimento das datas.
- **O que correu mal:** A sincronização, por causa das issues que dependiam de outras.
- **Desafio a vigiar:** A participação de todos os membros nas reuniões diárias.
- **O que vamos mudar na Sprint 3:** Vamos penalizar os membros que atrasarem na submissão de ficheiros pertinentes.

## 5. Contribuições e revisão de código por membro

| Pessoa | Contribuição na Sprint 2 | Pull Requests | PRs de colegas integrados (merge) e comentário |
|---|---|---|---|
| A | Registo e listagem de utilizadores; associação do coordenador a um turno. | [#76](https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/76), [#79](https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/79) | [#74](https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/74), [#77](https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/77), [#81](https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/81); comentário: [por indicar] |
| B | Versão final do modelo de dados ER e actualização do schema. | [#78](https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/78), [#82](https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/82) | [#80](https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/80); comentário: [por indicar] |
| C | Registo da Sprint 2; plano de testes manuais; gestão de alunos; lista e formulário de aluno. | [#75](https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/75), [#77](https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/77), [#81](https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/81) | [#78](https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/78), [#83](https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/83); comentário: [por indicar] |
| D | Pesquisa e filtro das listas; diagrama de classes; modal de confirmação. | [#74](https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/74), [#80](https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/80), [#83](https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/83) | [#76](https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/76), [#79](https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/79); comentário: [por indicar] |

## 6. Medidas de fluxo

| Medida | Valor | Como foi calculada |
|---|---|---|
| WIP máximo | [confirmar no quadro] | maior número de itens em «Em curso» ao mesmo tempo |
| Débito (throughput) | 12 issues fechadas (#44 a #55) | issues fechadas na sprint; ver na secção 3 as que ficaram parciais |
| Idade do item mais antigo | 2 dias (aproximado) | #44, de 24/12 (planeamento) a 26/12 (fecho) |

### Tempo de ciclo de três issues

O início é aproximado pela data do primeiro commit.

| Issue | Início | Fim | Tempo de ciclo |
|---|---|---|---|
| #53 Pesquisar e filtrar as listas | 25/12 | 26/12 | 1 dia |
| #51 Gerir alunos | 25/12 | 26/12 | 1 dia |
| #45 Registar e listar utilizadores | 26/12 | 26/12 | menos de 1 dia |

## 7. Evidências e encerramento

- Quadro no fim da sprint: ![Quadro](../imagens/)
- `git log --oneline --graph`: ![Git log](../imagens/)
- Etiqueta `sprint-2`.
