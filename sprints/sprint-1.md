# Sprint 1: 20 a 23 de Dezembro de 2026

**Objectivo da Sprint:** login a funcionar sobre uma estrutura base.

**Equipa**

| Pessoa | Papel | Nome |
|---|---|---|
| A | Scrum Master | Baptista Coelho Leandro Francisco|
| B | Developer | Frederico Dorivaldo Epalanga Bernardo |
| C | Developer | João Bundo Dos Santos Goanga |
| D | Product Owner | Milonga Vitória Gomes Graciano |

## 1. Planeamento (20 de Dezembro)

**Issues escolhidas para a Sprint 1**

| Pessoa | Issue | Tipo | Prazo |
|---|---|---|---|
| A | Registo da Sprint 1 | DOCUMENTAÇÃO | 20 a 23 Dez |
| A | processo.md: eventos adaptados (actividade 3) | DOCUMENTAÇÃO | 20 a 21 Dez |
| A | Abrir a aplicação no navegador | CÓDIGO | 20 a 21 Dez |
| A | processo.md: regras do quadro (actividade 5) | DOCUMENTAÇÃO | 22 a 23 Dez |
| A | Iniciar e terminar sessão | CÓDIGO | 22 a 23 Dez |
| B | processo.md: valores do grupo e equipa (actividades 1 e 2) | DOCUMENTAÇÃO | 20 a 21 Dez |
| B | Usar a aplicação no computador e no telemóvel | CÓDIGO | 20 a 21 Dez |
| B | processo.md: Scrum e Kanban, e ferramentas (actividade 7) | DOCUMENTAÇÃO | 22 a 23 Dez |
| B | Modelo de dados (ER): rascunho | DOCUMENTAÇÃO | 22 a 23 Dez |
| B | Gerir turnos | CÓDIGO | 22 a 23 Dez |
| C | Actores, perfis e diagrama de casos de uso (actividade 10) | DOCUMENTAÇÃO | 20 a 23 Dez |
| C | processo.md: Objectivo do Produto, da Sprint 1 e DoD (actividade 4) | DOCUMENTAÇÃO | 20 a 21 Dez |
| C | processo.md: regras de uso da IA (actividade 8) | DOCUMENTAÇÃO | 22 a 23 Dez |
| C | Receber mensagens de erro claras | CÓDIGO | 22 a 23 Dez |
| D | Documento de requisitos | DOCUMENTAÇÃO | 20 a 21 Dez |
| D | Protótipo da interface | DOCUMENTAÇÃO | 20 a 23 Dez |
| D | Histórias de utilizador como issues e lista do produto (actividade 10) | DOCUMENTAÇÃO | 22 a 23 Dez |
| D | processo.md: desafio a vigiar (actividade 6) | DOCUMENTAÇÃO | 22 a 23 Dez |
| D | Testar com dados fictícios | CÓDIGO | 20 a 23 Dez |

**Notas do planeamento:** [
                            DECISÕES TOMADAS: Faz-se o PR pelo menos até as 21hrs, Em caso de atraso de uma tarefa, se um dos elementos estiver livre poderá ajudar o outro a terminar a sua tarefa;
                            RISCOS IDENTIFICADOS: Sobrecarga de tarefas;]

## 2. Reuniões diárias

Formato escrito: três linhas por membro (o que fiz ontem, o que faço hoje, impedimentos).

### 20 de Dezembro
*(o planeamento substitui a reunião diária)*

### 21 de Dezembro
- **A:** Ontem: Dirigiu e efectuou o planeamento, fiz o documento primario da sprint-1 · Hoje: Fiz acompanhamento das tarefas dos outros colegas, fiz a abertura da aplicaçãpo no navegador, completei as regras do quadro o processo.md · Impedimentos: Nenhum

- **B:** Ontem: participou do planeamento. Hoje: elaborou o ficheiro processo.md, documentando os valores do Scrum para o grupo e a equipa, e analisou o Guia do Scrum 2020 para validar os critérios de aceitação. Impedimentos: pull request que está por fazer.

- **C:** Ontem: participou do planeamento. Hoje: elaborou o ficheiro processo.md, documentando os 3 compromissos scrum e analisou o guia do scrum 2020 para validar os critérios de aceitação. Impedimentos: pull request ainda não criado por conta de imprevistos técnicos.

- **D:**  Ontem: Participou da reunião de planeamento na abertura da sprint · Hoje: Criou o documento de requisitos completo, incluindo actores e perfis, requisitos funcionais e não funcionais, histórias de utilizador e critérios de aceitação · Impedimentos: Nenhum.

### 22 de Dezembro

- **A:** Não apresentou actualização das actividades realizadas.

- **B:** Ontem: criou o documento de requisitos e trabalhou na documentação do projecto, incluindo a definição dos valores da equipa e a forma de combinar Scrum e Kanban. Hoje: continuou a documentação no `processo.md`, iniciou a elaboração do modelo de dados (ER) e realizou a revisão dos Pull Requests dos colegas Milonga e João, verificando os critérios de aceitação e aprovando as alterações. Impedimentos: nenhum.

- **C:** Ontem: elaborou o `processo.md`. Hoje: analisou o feedback recebido sobre a Actividade 8, corrigiu e aprofundou a comparação entre a resposta da IA e o Scrum Guide 2020. Incluiu os limites de duração dos eventos Scrum e actualizou as regras de utilização da IA, incluindo validação de código, revisão documental, transparência e protecção de dados. Impedimentos: nenhum.

- **D:** Ontem: criou o documento de requisitos. Hoje: adicionou a secção 6 (Desafio a vigiar) ao `processo.md`, identificando os benefícios e desafios do Kanban e as medidas para reduzir o desafio escolhido pelo grupo. Impedimentos: nenhum.

### 23 de Dezembro
- **A:** Ontem: fechei a documentação do processo (eventos adaptados e regras do quadro), o servidor (#2, #3, #4) e registei a reunião diária de 21 Dez. Hoje: implementei o login e o logout (#5), com BCrypt, sessão de 30 minutos de inactividade e página de login. Impedimentos: a tabela `utilizador` e o director de teste na base de dados dependem do `schema.sql` do B.

- **B:** /*Ontem: sem resposta do B. Hoje: sem resposta do B; no quadro, a #7 continua em curso, a #9 está em revisão e a #10 por começar. Impedimentos: o `schema.sql` e o layout base ainda não foram integrados, o que bloqueia a tabela do A e os testes do D.*/

- **C:** Ontem: continuação dos trabalhos de implementação e documentação das tarefas. Hoje: elaboração dos ficheiros `diagrama-de-casos-de-uso.puml` e `actores-e-perfis.md`. Impedimentos: falta de conhecimento sobre como fazer um diagrama de casos de uso; falta a parte do B.

- **D:** Ontem: adicionei a secção 6 (Desafio a vigiar) ao `processo.md`. Hoje: preparei os dados fictícios em SQL, desenvolvi os protótipos das interfaces no draw.io e actualizei o README com as instruções de visualização. Impedimentos: os testes aguardam a implementação da base de dados (`schema.sql`).

## 3. Revisão da Sprint (23 de Dezembro)

**Objectivo atingido?** [sim]

**O que ficou concluído:** [lista de issues fechadas]

**O que não ficou concluído:** [Tudo concluído]

**Demonstração:** [Ainda não huve demonstração]

**Alterações à lista do produto:** [Nada]

## 4. Retrospectiva (23 de Dezembro)

- **O que correu bem:** [Cumprimento das datas]
- **O que correu mal:** [A sincronização, por causa das issues que dependiam de outras]
- **O que vamos mudar na Sprint 2:** [Vamos sincronizar as issues e fazer com que a dependencia não seja notada]

## 5. Contribuição e revisão de código por membro

| Pessoa | Contribuição na Sprint 1 | PRs abertos | Revisão feita a um colega (PR e comentário) |
|---|---|---|---|
| A | Registo da Sprint 1 (planeamento, reuniões diárias, revisão e retrospectiva). Documentação: eventos do Scrum adaptados (#2) e regras do quadro (#4). Código: servidor HTTP com estrutura de pastas, `/api/saude` e página 404 (#3); login e logout com BCrypt, sessão de 30 minutos de inactividade e página de login (#5, tabela `utilizador` pendente do `schema.sql`). | [https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/56, https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/58, https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/60, https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/66] | [https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/68, https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/67, https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/62, https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/59, https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/57] |

| B | Documentação: valores do grupo e equipa (#6) e Scrum e Kanban com ferramentas (#8). Modelo de dados ER: rascunho (#9, em revisão). Código: layout base (#7, em curso) e gestão de turnos (#10, por começar). | [https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/68, https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/64, https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/62] | [https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/56
https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/60, https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/61, https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/62 ] |

| C | Documentação: Objectivo do Produto, da Sprint e Definição de Pronto (#12), regras de uso da IA (#13), actores, perfis e diagrama de casos de uso (#11). Código: mensagens de erro claras (#14). | [https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/59, https://github.com/PollyWanassi/caderneta-digital-G01-v2/pulls?q=is%3Apr+author%3A%40me] | [https://github.com/PollyWanassi/caderneta-digital-G01-v2/pulls?q=is%3Apr+reviewed-by%3A%40me ] |

| D | Documentação: documento de requisitos (#15), protótipo da interface (#16), histórias de utilizador como issues e lista do produto (#17) e desafio a vigiar (#18). Código: dados fictícios (#19, em curso, a aguardar o `schema.sql`). | [https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/67, https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/63, https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/57] | [https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/66, https://github.com/PollyWanassi/caderneta-digital-G01-v2/pull/65] |
## 6. Medidas de fluxo

| Medida | Valor | Como foi calculada |
|---|---|---|
| WIP máximo | [4] | maior número de itens em «Em curso» ao mesmo tempo |
| Débito (throughput) | [15] issues | issues concluídas na sprint |
| Idade do item mais antigo | [4] dias | #7, em curso desde [20/12/2026] |

**Tempo de ciclo de 3 issues**

| Issue | Início | Fim | Tempo de ciclo |
|---|---|---|---|
| [#2 processo.md: eventos adaptados] | [20/12] | [21/12] | [1] dias |
| [#3 Abrir a aplicação no navegador ] | [20/12] | [21/12] | [1] dias |
| [#4 processo.md: regras do quadro ] | [22/12] | [23/12] | [1] dias |

## 7. Evidências

- Quadro no fim da sprint: `![Quadro](imagens/Captura de ecrã 2026-12-23 234833.png")`
- `git log --oneline --graph`: `![Git log](imagens/sprint-1-git-log.png)`
- Etiqueta criada: `sprint-1`