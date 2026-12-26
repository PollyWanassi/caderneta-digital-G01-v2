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
| A — Scrum Master | Registo da Sprint 2 (`sprints/sprint-2.md`) | DOCUMENTAÇÃO | 24–27 Dez. |
| A — Scrum Master | Registar e listar utilizadores | CÓDIGO | 24–25 Dez. |
| A — Scrum Master | Associar cada coordenador a um turno | CÓDIGO | 26–27 Dez. |
| B — Developer | Modelo de dados (ER): versão final | DOCUMENTAÇÃO | 24–25 Dez. |
| B — Developer | Gerir cursos e classes | CÓDIGO | 24–25 Dez. |
| B — Developer | Gerir as turmas do meu turno | CÓDIGO | 26–27 Dez. |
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
- **A:** Ontem: Dirigiu a reunião de planeamento na abertura da sprint · Hoje: Revisei as tarefas da sprint 2, analisando prioridades para poder começar
- **B:** Ontem: Participou da reunião de planeamento na abertura da sprint · Hoje: Deu uma revisão nas tarefas da sprint analisando o tem por se fazer.
- **C:** Ontem: participei do planeamento. Hoje: implementação da funcionalidade de gestão de alunos, incluindo registo, listagem, edição e desactivação, integração com a API e preparação dos casos de teste manuais. Impedimentos: ausência de dados nas tabelas de referência da base de dados e inexistência do endpoint /api/turmas.
- - **D:** Ontem: Participou da reunião de planeamento na abertura da sprint · Hoje: Criei as tabelas reutilizáveis com filtros de pesquisa e as funções de acessibilidade que permitem usar as tabelas com teclado foram incluídas · Impedimentos: Nenhum.

### 26 de Dezembro
- **A:**  Ontem: Revisei as tarefas da sprint 2, analisando prioridades para poder começar · Hoje: Fiz a issue 45: Registar e listar utilizadores. Impedimentos: 
- **B:** Não apresentado.
- **C:** Ontem: trabalhei na gestão de alunos. Hoje: Elaborei o plano de testes manuais. Impedimentos: Falta de alguns filtros e ficheiros a testar.
- **D:** Ontem:Criei as tabelas reutilizáveis com filtros de pesquisa e as funções de acessibilidade que permitem usar as tabelas com teclado foram incluídas. Hoje:comecei o diagrama de classes. Impedimentos: Nenhum.

### 27 de Dezembro
- **A:** Ontem: [preencher] · Hoje: [preencher] · Impedimentos: [preencher]
- **B:** Ontem: [preencher] · Hoje: [preencher] · Impedimentos: [preencher]
- **C:** Ontem: [preencher] · Hoje: [preencher] · Impedimentos: [preencher]
- **D:** Ontem: [preencher] · Hoje: [preencher] · Impedimentos: [preencher]

## 3. Revisão da Sprint — 27 de Dezembro

### Objectivo da Sprint
[Indicar se o objectivo — utilizadores, estrutura escolar, turmas e alunos com acesso por perfil — foi atingido, parcialmente atingido ou não atingido.]

### Issues concluídas
- [Issue, responsável e ligação para o Pull Request]
- [Issue, responsável e ligação para o Pull Request]

### Issues não concluídas ou parcialmente concluídas
- [Issue, estado actual e motivo]
- [Registar dependências ou bloqueios que tenham afectado a conclusão.]

### Demonstração e feedback
- **Funcionalidades demonstradas:** [preencher]
- **Feedback recebido:** [preencher]
- **Alterações à lista do produto:** [preencher ou indicar «Nenhuma».]

## 4. Retrospectiva — 27 de Dezembro

- **O que correu bem:** [preencher com factos observados durante a Sprint.]
- **O que correu mal:** [preencher com dificuldades e respectivas causas.]
- **Desafio a vigiar:** rever o desafio identificado na Sprint 1 e indicar se continua presente, que evidências foram observadas e que medida será adoptada.
- **O que vamos melhorar na Sprint 3:** [acções concretas, responsável e, se possível, prazo.]

## 5. Contribuições e revisão de código

| Pessoa | Contribuições previstas na Sprint 2 (actualizar com o que foi efectivamente entregue) | Pull Requests | Revisão feita a um colega |
|---|---|---|---|
| A | Registo/listagem de utilizadores; associação de cada coordenador a um turno. | [links] | [PR revisto e comentário efectuado] |
| B | Versão final do modelo de dados ER; gestão de cursos e classes; gestão de turmas do turno. | [links] | [PR revisto e comentário efectuado] |
| C | Registo da Sprint 2; plano de testes manuais; gestão de alunos (tabela/classe, DAO, serviço e handler); página de lista e formulário de aluno. | [links] | [PR revisto e comentário efectuado] |
| D | Pesquisa e filtragem das listas; diagrama de classes (opcional); confirmação antes de operações irreversíveis. | [links] | [PR revisto e comentário efectuado] |

## 6. Plano de testes manuais — contribuição de C

Cada caso de teste deve conter: **identificador, passos, resultado esperado, resultado obtido e estado**.

O plano deve abranger os módulos do produto mínimo e incluir testes no computador e no telemóvel. Para esta Sprint, devem ficar contemplados, pelo menos, os fluxos de login, perfis, turmas e alunos, articulando com os responsáveis de cada módulo.

### Casos relativos à gestão de alunos a registar

- Registar aluno com todos os campos válidos.
- Tentar registar um aluno com número de processo repetido.
- Validar campos obrigatórios e formatos.
- Listar alunos activos.
- Editar os dados de um aluno.
- Desactivar um aluno e confirmar que deixa de aparecer na listagem por omissão.
- Confirmar que os dados do aluno desactivado permanecem guardados.
- Verificar o filtro por turno quando a associação do coordenador ao turno estiver concluída.
- Testar a lista e o formulário no computador, no telemóvel e apenas com o teclado.

| ID | Passos | Resultado esperado | Resultado obtido | Estado |
|---|---|---|---|---|
| ALU-01 | [preencher] | [preencher] | [preencher] | [Pendente/Passou/Falhou] |
| ALU-02 | [preencher] | [preencher] | [preencher] | [Pendente/Passou/Falhou] |
| ALU-03 | [preencher] | [preencher] | [preencher] | [Pendente/Passou/Falhou] |

## 7. Medidas de fluxo

Preencher com os dados reais do quadro Kanban no fim da Sprint.

| Medida | Valor | Método |
|---|---|---|
| WIP máximo | [valor] | Maior número de itens simultaneamente em «Em curso». |
| Débito (throughput) | [número] issues | Número de issues concluídas durante a Sprint. |
| Idade do item mais antigo | [número] dias | Idade do item que permaneceu mais tempo em curso, segundo as datas do quadro. |

### Tempo de ciclo de três issues

| Issue | Data de entrada em «Em curso» | Data de conclusão | Tempo de ciclo |
|---|---|---|---|
| [issue 1] | [data] | [data] | [dias] |
| [issue 2] | [data] | [data] | [dias] |
| [issue 3] | [data] | [data] | [dias] |

## 8. Evidências e encerramento

- [ ] Quadro Kanban no fim da Sprint.
- [ ] Registo de `git log --oneline --graph`.
- [ ] Pull Requests do planeamento, reuniões diárias, revisão e retrospectiva.
- [ ] Pull Requests de implementação e respectivas revisões.
- [ ] Casos de teste manuais preenchidos com resultados.
- [ ] Secção «Desafio a vigiar» revista na retrospectiva.
- [ ] Etiqueta `sprint-2` criada no último commit da Sprint.

