# REGISTO DE TESTES MANUAIS
## Issue: Gestão de Alunos — Caderneta Digital

**História de utilizador:** Como coordenador, quero registar, listar, editar e desactivar alunos, para ter os dados deles num só lugar.

**Objectivo:** Verificar o funcionamento das operações de gestão de alunos e o cumprimento dos critérios de aceitação.

**Ambiente de teste:** Aplicação Caderneta Digital — ambiente local.

**Módulo:** Gestão de Alunos.

---

### TM01 — Registo de aluno com dados válidos

**Pré-condição:** O utilizador está autenticado e existe pelo menos uma turma disponível.

**Passos:**
1. Aceder à página de gestão de alunos.
2. Seleccionar a opção «Novo Aluno».
3. Preencher o número de processo.
4. Preencher o nome.
5. Indicar a data de nascimento.
6. Seleccionar o sexo.
7. Introduzir o contacto.
8. Seleccionar uma turma.
9. Submeter o formulário.

**Resultado esperado:** O aluno é registado com sucesso e fica disponível na listagem.

**Resultado obtido:** 

**Estado:** Pendente de execução.

### TM02 — Registo com número de processo repetido

**Pré-condição:** Já existe um aluno registado com determinado número de processo.

**Passos:**
1. Aceder ao formulário de registo.
2. Introduzir um número de processo já existente.
3. Preencher os restantes campos correctamente.
4. Submeter o formulário.

**Resultado esperado:** O sistema recusa o registo e apresenta uma mensagem de erro. Não deve criar um segundo aluno com o mesmo número de processo.

**Resultado obtido:** 

**Estado:** Pendente de execução.

### TM03 — Listagem de alunos

**Pré-condição:** Existem alunos activos registados.

**Passos:**
1. Aceder à página de gestão de alunos.
2. Consultar a tabela de alunos.

**Resultado esperado:** O sistema apresenta os alunos activos registados.

**Resultado obtido:**

**Estado:** Pendente de execução.

### TM04 — Edição dos dados de um aluno

**Pré-condição:** Existe pelo menos um aluno registado.

**Passos:**
1. Localizar um aluno na listagem.
2. Seleccionar a opção «Editar».
3. Alterar um ou mais dados.
4. Guardar as alterações.
5. Consultar novamente os dados do aluno.

**Resultado esperado:** As alterações são guardadas e os novos dados são apresentados na listagem.

**Resultado obtido:**

**Estado:** Pendente de execução.

### TM05 — Desactivação de aluno

**Pré-condição:** Existe um aluno activo.

**Passos:**
1. Localizar o aluno na listagem.
2. Seleccionar a opção «Desactivar».
3. Confirmar a operação, caso seja solicitada.
4. Consultar novamente a listagem.

**Resultado esperado:** O aluno deixa de aparecer na listagem por omissão.

**Resultado obtido:**

**Estado:** Pendente de execução.

### TM06 — Conservação dos dados de aluno desactivado

**Pré-condição:** Existe um aluno que já foi desactivado.

**Passos:**
1. Identificar o aluno desactivado.
2. Consultar a base de dados ou efectuar uma consulta autorizada que permita verificar o registo.
3. Confirmar se os dados continuam armazenados.

**Resultado esperado:** O registo do aluno permanece na base de dados, embora esteja desactivado. A operação não deve eliminar permanentemente os seus dados.

**Resultado obtido:**

**Estado:** Pendente de execução.

### TM07 — Filtragem de alunos por turno

**Pré-condição:** Existem alunos associados a turmas de turnos diferentes.

**Passos:**
1. Autenticar-se como coordenador.
2. Consultar os alunos do turno associado à sua conta.
3. Verificar os alunos apresentados.
4. Tentar consultar alunos de outro turno, respeitando as permissões da aplicação.

**Resultado esperado:** A consulta apresenta apenas os alunos correspondentes ao turno autorizado para o coordenador.

**Resultado obtido:**

**Estado:** Pendente de execução.

---

## Resumo dos testes

| Identificador | Funcionalidade | Estado |
|---|---|---|
| TM01 | Registo de aluno | Pendente |
| TM02 | Recusa de número repetido | Pendente |
| TM03 | Listagem de alunos | Pendente |
| TM04 | Edição de aluno | Pendente |
| TM05 | Desactivação de aluno | Pendente |
| TM06 | Conservação dos dados | Pendente |
| TM07 | Filtragem por turno | Pendente |

**Conclusão:** A execução destes testes permitirá verificar se as funcionalidades implementadas cumprem os critérios de aceitação da issue de gestão de alunos.

**Responsável pela execução:**

**Data de execução:** 25 / 12 / 2026