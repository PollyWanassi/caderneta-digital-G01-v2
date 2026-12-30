# Sprint 3 — 28 a 31 de Dezembro de 2026

> **Objectivo da Sprint:** Implementar perfis e controlo de acesso, ocorrências com vários alunos e primeiras medidas, garantindo que cada utilizador acede apenas às funcionalidades permitidas pelo seu perfil.

**Equipa**

| Pessoa | Papel | Nome |
|---|---|---|
| A | Scrum Master | Baptista Coelho Leandro Francisco |
| B | Developer | Frederico Dorivaldo Epalanga Bernardo |
| C | Developer | João Bundo Dos Santos Gonga |
| D | Product Owner | Milonga Vitória Gomes Graciano |

## 1. Planeamento da Sprint — 28 de Dezembro

### Issues seleccionadas e distribuição do trabalho

| Pessoa | Issue | Tipo | Prazo |
|---|---|---|---|
| A — Scrum Master | Registo da Sprint 3 (`sprints/sprint-3.md`) | DOCUMENTAÇÃO | 28–31 Dez. |
| A — Scrum Master | Ver só o que o meu perfil permite | CÓDIGO | 28–29 Dez. |
| A — Scrum Master | Associar alunos a uma turma | CÓDIGO | 30–31 Dez. |
| B — Developer | README: manual do utilizador (parte 1) | DOCUMENTAÇÃO | 28–31 Dez. |
| B — Developer | Listar e consultar ocorrências | CÓDIGO | 28–29 Dez. |
| B — Developer | Editar uma ocorrência | CÓDIGO | 30–31 Dez. |
| C — Developer | Diagrama de sequência: login e registo de ocorrência (opcional) | DOCUMENTAÇÃO | 28–31 Dez. |
| C — Developer | Registar uma ocorrência | CÓDIGO | 28–29 Dez. |
| C — Developer | Associar vários alunos e definir o papel de cada um | CÓDIGO | 30–31 Dez. |
| D — Product Owner | README: documentação técnica | DOCUMENTAÇÃO | 28–31 Dez. |
| D — Product Owner | Registar as medidas aplicadas a um aluno | CÓDIGO | 28–29 Dez. |
| D — Product Owner | Consultar, editar e desactivar utilizadores | CÓDIGO | 30–31 Dez. |

### Dependências e regras relevantes

- A associação de alunos a uma turma depende da existência das funcionalidades de gestão de turmas e alunos.
- A associação de vários alunos a uma ocorrência depende da implementação do registo de ocorrências.
- O registo de medidas depende da existência das ocorrências e da associação dos alunos.
- O controlo de acesso deve ser validado no servidor, não apenas através da ocultação de opções no menu.
- A consulta, edição e desactivação de utilizadores deve estar disponível exclusivamente ao perfil DIRECTOR.
- Os testes serão realizados manualmente, conforme definido nas sprints anteriores.
- O registo da Sprint deve ser actualizado diariamente e submetido por Pull Request.

## 2. Reuniões diárias

Registar em cada dia, por membro, três pontos: **Ontem**, **Hoje** e **Impedimentos**.

### 28 de Dezembro

*(O planeamento substitui a reunião diária.)*

### 29 de Dezembro

- **A:** Ontem: Participei no planeamento da Sprint. Hoje: Corrigi problemas de compatibilidade entre utilizadores, alunos, base de dados e associação de coordenadores aos turnos. Impedimentos: Problemas de arranque do main e incompatibilidade com a base de dados antiga.
- **B:** Ontem: Participei no planeamento da Sprint. Hoje: Trabalhei na documentação do manual do utilizador e na implementação da listagem e consulta de ocorrências. Impedimentos: Nenhum.
- **C:** Ontem: Ontem: participei do planeamento. Hoje: implementei o registo de ocorrências (enums, DAO, serviço, handler e formulário em secções). Impedimentos: ligar as camadas.
- **D:** Ontem: Participei da reunião de planeamento da sprint. Hoje: implementei as funcionalidades relacionadas as medidas. impedimentos: Nenhum.

### 30 de Dezembro

- **A:** Ontem: Corrigi os problemas que impediam o arranque do main. Hoje: Implementei a gestão de coordenadores, incluindo criação de contas, troca obrigatória de palavra-passe e atribuição de turnos. Impedimentos: Falta testar no navegador, abrir o PR e garantir a integração com as alterações do B.
- **B:** Ontem: Trabalhei na listagem e consulta de ocorrências. Hoje: Dei continuidade à implementação das funcionalidades de consulta e edição de ocorrências. Impedimentos: Dependência das tarefas dos outros colegas.
- **C:**    Ontem: implementei o registo de ocorrências. Hoje: resolvi os conflitos com a main (PR #85 integrado) e implementei a associação de alunos às ocorrências. Impedimentos: Nenhum.
- **D:** Ontem: implementei o as funcionalidades para as medidas. Hoje: a conexão das medidas com a base de dados e fiz página de visualização das medidas e do seu cadastro. Impedimentos: O teste do registo não foi realizado porque as ocorrências e alunos não foram registados até ao momento.

### 31 de Dezembro

- **A:** Ontem: [preencher] · Hoje: [preencher] · Impedimentos: [preencher].
- **B:** Ontem: [preencher] · Hoje: [preencher] · Impedimentos: [preencher].
- **C:** Ontem: [preencher] · Hoje: [preencher] · Impedimentos: [preencher].
- **D:** Ontem: [preencher] · Hoje: [preencher] · Impedimentos: [preencher].

## 3. Revisão da Sprint (31 de Dezembro)

**Objectivo atingido?** [Sim / Parcialmente / Não — justificar.]

**O que ficou concluído e integrado na `main`:**

- [Número da issue] — [Nome da funcionalidade] ([link do PR]).
- [Número da issue] — [Nome da funcionalidade] ([link do PR]).
- [Número da issue] — [Nome da funcionalidade] ([link do PR]).

**O que não ficou concluído ou ficou parcial:**

- [Número da issue] — [Descrever o que falta e o estado actual].
- [Número da issue] — [Descrever o que falta e o estado actual].

**Demonstração do cenário «discussão no intervalo»:**

- Estado: [Enviada ao coordenador / Representada pelo Product Owner / Pendente].
- Evidência ou observação: [Inserir informação].

**Alterações à lista do produto:**

[Indicar se houve alterações ou se as funcionalidades pendentes passam para a próxima Sprint.]

## 4. Retrospectiva — 31 de Dezembro

- **O que correu bem:** [Preencher.]
- **O que correu mal:** [Preencher.]
- **Desafio a vigiar:** [Preencher.]
- **O que vamos mudar na próxima Sprint:** [Preencher.]

## 5. Contribuições e revisão de código por membro

| Pessoa | Contribuição na Sprint 3 | Pull Requests | PRs de colegas integrados (merge) e comentário |
|---|---|---|---|
| A | [Descrever as contribuições realizadas.] | [Links dos PRs.] | [PRs revistos e comentário efectuado.] |
| B | [Descrever as contribuições realizadas.] | [Links dos PRs.] | [PRs revistos e comentário efectuado.] |
| C | [Descrever as contribuições realizadas.] | [Links dos PRs.] | [PRs revistos e comentário efectuado.] |
| D | [Descrever as contribuições realizadas.] | [Links dos PRs.] | [PRs revistos e comentário efectuado.] |

## 6. Medidas de fluxo

| Medida | Valor | Como foi calculada |
|---|---|---|
| WIP máximo | [Confirmar no quadro] | Maior número de itens em «Em curso» ao mesmo tempo. |
| Débito (throughput) | [Número de issues fechadas] | Total de issues fechadas durante a Sprint. |
| Idade do item mais antigo | [Número de dias] | Tempo entre a entrada do item no quadro e o encerramento da Sprint ou conclusão do item. |

### Tempo de ciclo de três issues

O início é aproximado pela data do primeiro commit e o fim corresponde à conclusão da issue.

| Issue | Início | Fim | Tempo de ciclo |
|---|---|---|---|
| [Issue 1] | [Data] | [Data] | [Duração] |
| [Issue 2] | [Data] | [Data] | [Duração] |
| [Issue 3] | [Data] | [Data] | [Duração] |

## 7. Evidências e encerramento

- **Quadro no fim da Sprint:** ![Quadro](../imagens/)
- **Git log (`git log --oneline --graph`):** ![Git log](../imagens/)
- **Demonstração do cenário «discussão no intervalo»:** [Inserir evidência ou link, se disponível.]
- **Etiqueta:** `sprint-3`.
- **Pull Request do registo da Sprint:** [Inserir link do PR.]