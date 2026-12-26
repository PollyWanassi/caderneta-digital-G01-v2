# Plano de testes manuais: Caderneta Digital do Coordenador

Sprint 2. Cobre os módulos do produto mínimo, no computador e no telemóvel.

## 1. Modelo de caso de teste

| ID | Passos | Resultado esperado | Resultado obtido | Estado |
|---|---|---|---|---|
| XXX-00 | Pré-condição e acções, por ordem | O que o sistema deve fazer | O que aconteceu de facto | Ver abaixo |

**Estados:** Por testar · Passou · Falhou · Bloqueado (a funcionalidade ou os dados ainda não existem).

Quem executa escreve o resultado obtido, muda o estado e regista nome e data na secção 9. Um caso que falhe deve ter uma issue associada.

## 2. Preparação

Arrancar com `cd backend` e `mvn compile exec:java`, e abrir `http://localhost:7070`.

| Utilizador (fictício) | Palavra-passe | Perfil |
|---|---|---|
| director | Director#2026 | Director |
| coordenador | Coord#2026 | Coordenador |

Para os testes de alunos é preciso haver turmas. Enquanto não houver a página de turmas, executar este SQL uma vez em `backend/caderneta.db`:

```sql
INSERT OR IGNORE INTO turno (nome) VALUES ('Manhã'), ('Tarde');
INSERT OR IGNORE INTO curso (nome) VALUES ('Informática');
INSERT OR IGNORE INTO classe (nome) VALUES ('10.ª Classe');
INSERT OR IGNORE INTO turma (nome, ano_lectivo, turno_id, curso_id, classe_id)
SELECT 'Turma A', '2026/2027', t.id, c.id, k.id FROM turno t, curso c, classe k
WHERE t.nome IN ('Manhã','Tarde') AND c.nome = 'Informática' AND k.nome = '10.ª Classe';
```

**Telemóvel:** ligar à mesma rede Wi-Fi do computador e abrir `http://IP-DO-COMPUTADOR:7070`. Em alternativa, usar o modo de dispositivo do navegador a 360 px e anotar que foi simulado.

## 3. Login

| ID | Passos | Resultado esperado | Resultado obtido | Estado |
|---|---|---|---|---|
| CT-L01 | Sem sessão, abrir `/` | Vai para o ecrã de login | | Por testar |
| CT-L02 | Entrar como `director` com a palavra-passe certa | Mostra «Sessão iniciada como director (DIRECTOR).» | | Por testar |
| CT-L03 | Entrar com a palavra-passe errada | «Utilizador ou palavra-passe incorrectos.» | | Por testar |
| CT-L04 | Entrar com um utilizador que não existe | A mesma mensagem do CT-L03 | | Por testar |
| CT-L05 | Deixar um campo vazio e submeter | O navegador impede o envio e assinala o campo | | Por testar |
| CT-L06 | Clicar em «Terminar sessão» e depois voltar atrás e recarregar | Fica no ecrã de login | | Por testar |
| CT-L07 | Sem sessão, abrir `/api/eu` | Erro «Sessão inválida ou expirada. Inicie sessão.» | | Por testar |
| CT-L08 | Entrar, esperar mais de 30 minutos sem actividade e recarregar | Volta ao login | | Por testar |

## 4. Utilizadores e perfis

| ID | Passos | Resultado esperado | Resultado obtido | Estado |
|---|---|---|---|---|
| PER-01 | Como director, abrir Gestão de Turnos | A lista de turnos aparece | | Por testar |
| PER-02 | Como coordenador, abrir `/api/turnos` | Recusado (403): «Apenas o Director pode gerir turnos.» | | Por testar |
| PER-03 | Sem sessão, abrir `/api/alunos` | Recusado (401), sem dados de alunos | | Por testar |
| PER-04 | Como coordenador, ver o menu | Não mostra opções exclusivas do director (Sprint 3) | | Por testar |
| PER-05 | Sem permissão, abrir por URL `/pages/turnos.html` | Mostra «acesso negado» (Sprint 3) | | Por testar |
| PER-06 | Como director, registar um utilizador com nome, nome de utilizador, palavra-passe e perfil | Aparece na lista com perfil e estado | | Bloqueado |
| PER-07 | Registar um nome de utilizador já existente | Registo recusado com mensagem | | Bloqueado |
| PER-08 | Desactivar um utilizador e tentar entrar com ele | Acesso recusado | | Bloqueado |
| PER-09 | Atribuir um turno a um coordenador e entrar com essa conta | Vê apenas turmas e alunos desse turno | | Bloqueado |

## 5. Turmas

| ID | Passos | Resultado esperado | Resultado obtido | Estado |
|---|---|---|---|---|
| TUR-01 | Como coordenador, registar uma turma com curso, classe e turno | A turma aparece na lista | | Bloqueado |
| TUR-02 | Registar outra turma igual | Registo recusado; não fica duplicada | | Bloqueado |
| TUR-03 | Submeter sem os campos obrigatórios | Não é enviado; o campo é assinalado | | Bloqueado |
| TUR-04 | Editar o nome de uma turma | A lista mostra o novo nome | | Bloqueado |
| TUR-05 | Remover uma turma sem alunos e confirmar | A turma sai da lista | | Bloqueado |
| TUR-06 | Remover uma turma com alunos | Recusado, com mensagem a explicar o motivo | | Bloqueado |
| TUR-07 | Entrar como coordenador da Manhã e listar turmas | Não aparecem turmas da Tarde | | Bloqueado |

## 6. Alunos

| ID | Passos | Resultado esperado | Resultado obtido | Estado |
|---|---|---|---|---|
| ALU-01 | «+ Novo Aluno», preencher n.º `TST-001`, nome `Aluno Teste`, data `2009-05-10`, sexo, contacto `900000010` e turma; «Guardar» | «Aluno registado com sucesso!» e o aluno aparece na lista | | Bloqueado |
| ALU-02 | Registar outro aluno com o n.º `TST-001` | «Já existe um aluno com este número de processo.» | | Bloqueado |
| ALU-03 | Guardar com o formulário vazio | Não é enviado; o primeiro campo em falta é assinalado | | Por testar |
| ALU-04 | Preencher o nome só com espaços e guardar | Recusado: «Introduza o nome do aluno.» | | Bloqueado |
| ALU-05 | Indicar uma data de nascimento futura | Recusado com mensagem | | Bloqueado |
| ALU-06 | Escrever `abc` no contacto | Recusado com mensagem | | Bloqueado |
| ALU-07 | Abrir a lista com alunos registados | Mostra os alunos activos, ordenados por nome | | Bloqueado |
| ALU-08 | «Editar» o `TST-001`, mudar o nome e guardar | «Aluno actualizado com sucesso!» e novo nome na lista | | Bloqueado |
| ALU-09 | «Desactivar» e escolher «Cancelar» na confirmação | O aluno continua na lista | | Bloqueado |
| ALU-10 | «Desactivar» e confirmar | O aluno deixa de aparecer na lista | | Bloqueado |
| ALU-11 | Depois do ALU-10, consultar a tabela `aluno` na base | O registo existe com `activo = 0` | | Bloqueado |
| ALU-12 | Registar novamente o n.º `TST-001` do aluno desactivado | Recusado como número repetido | | Bloqueado |
| ALU-13 | Entrar como coordenador da Manhã, com alunos nos dois turnos | Só aparecem alunos da Manhã | | Bloqueado |
| ALU-14 | Registar o nome `<b>Teste</b>` | Aparece como texto, sem negrito | | Bloqueado |
| ALU-15 | Pesquisar parte de um nome e depois um nome inexistente | A lista filtra; sem resultados: «Nenhum resultado. Altere a pesquisa ou o filtro.» | | Bloqueado |

ALU-01 a ALU-13 desenvolvem os casos TM01 a TM07 de `testes-manuais-gestao-alunos.md`.

## 7. Computador, telemóvel e teclado

| ID | Passos | Resultado esperado | Resultado obtido | Estado |
|---|---|---|---|---|
| PC-01 | No computador, fazer CT-L02, ALU-01, ALU-08 e ALU-10 | Tudo funciona, sem erros na consola | | Bloqueado |
| MOB-01 | No telemóvel, entrar e terminar sessão | Sem deslocamento horizontal; botões fáceis de tocar | | Por testar |
| MOB-02 | No telemóvel, abrir o menu e cada página | O menu abre e todas as páginas são alcançáveis | | Por testar |
| MOB-03 | No telemóvel, registar um aluno | Formulário numa coluna, sem cortes | | Bloqueado |
| MOB-04 | No telemóvel, ver a lista de alunos | A tabela desliza dentro do seu espaço; a página não | | Bloqueado |
| TEC-01 | Só com Tab, Shift+Tab, Enter e Espaço, fazer login, ALU-01 e ALU-10 | Tudo é possível e o foco está sempre visível | | Bloqueado |

## 8. Restantes módulos do produto mínimo

Casos iniciais, a detalhar por quem implementa cada módulo.

| ID | Resp. | Passos | Resultado esperado | Resultado obtido | Estado |
|---|---|---|---|---|---|
| TRN-01 | B | Turnos: como director, registar, editar e remover um turno sem uso | Cada operação aparece na lista; a remoção pede confirmação | | Por testar |
| TRN-02 | B | Turnos: registar um nome repetido | «Já existe um turno com esse nome.» | | Por testar |
| TRN-03 | B | Turnos: remover um turno com turmas | Recusado, explicando que está associado | | Por testar |
| CUR-01 | B | Cursos: registar, editar e remover; repetir um nome | Operações guardadas; nome repetido recusado | | Bloqueado |
| CLA-01 | B | Classes: registar, editar e remover; remover uma em uso | Operações guardadas; remoção em uso recusada | | Bloqueado |
| OCO-01 | C | Registar ocorrência com data, hora, local, tipo, gravidade e descrição | «Ocorrência registada» | | Bloqueado |
| OCO-02 | C | Associar três alunos, com os papéis autor, vítima e outro | A ocorrência aparece no histórico dos três | | Bloqueado |
| OCO-03 | C | Editar e depois remover a ocorrência | Alteração guardada; remoção pede confirmação | | Bloqueado |
| INT-01 | D | Adicionar duas testemunhas a uma ocorrência | Aparecem no detalhe da ocorrência | | Bloqueado |
| MED-01 | D | Registar uma medida com prazo anterior à data da decisão | Recusada com mensagem | | Bloqueado |
| MED-02 | D | Registar uma medida válida e marcá-la «cumprida» | Passa de «pendente» a «cumprida», com data | | Bloqueado |
| HIS-01 | A | Abrir o histórico de um aluno com ocorrências e medidas | Registos por ordem cronológica | | Bloqueado |

## 9. Quem preenche

| Pessoa | Casos | Executado por | Data |
|---|---|---|---|
| A | CT-L, PER, HIS | | |
| B | TUR, TRN, CUR, CLA | | |
| C | ALU, OCO, PC, MOB, TEC | | |
| D | INT, MED | | |
