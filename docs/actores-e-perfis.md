# Actores e Perfis de Utilizador

## 1. Actores que utilizam a aplicação

A aplicação Caderneta Digital do Coordenador de Turno possui dois perfis principais de utilizador: Director e Coordenador de Turno. Ambos são utilizadores autenticados, mas possuem permissões e responsabilidades diferentes, de acordo com as suas funções.

### 1.1. Director

**Descrição:** Responsável pela administração dos utilizadores e pela gestão da estrutura escolar, com acesso às informações gerais da instituição.

**Responsabilidades e funcionalidades:**

- Registar, listar, consultar, editar e desactivar utilizadores.
- Atribuir perfis aos utilizadores.
- Associar cada Coordenador a um único turno.
- Gerir turnos, cursos e classes.
- Gerar resumos do número de ocorrências por turma e por turno, num período seleccionado.
- Consultar informações gerais de todos os turnos, respeitando as permissões definidas.

**Classificação das funcionalidades:** As operações de gestão de utilizadores, perfis e estrutura escolar pertencem ao Produto Mínimo. A geração de resumos por turma e turno é uma funcionalidade Extra.

### 1.2. Coordenador de Turno

**Descrição:** Responsável pela gestão e acompanhamento das informações escolares e disciplinares dos alunos pertencentes ao turno que lhe foi atribuído.

**Responsabilidades e funcionalidades:**

- Gerir as turmas do seu turno.
- Registar, listar, consultar, editar e desactivar alunos.
- Associar alunos às respectivas turmas.
- Gerir encarregados de educação e associá-los aos alunos.
- Registar, consultar, listar, editar e remover ocorrências.
- Associar alunos às ocorrências e definir o papel de cada um.
- Registar e gerir intervenientes nas ocorrências.
- Gerir as medidas aplicadas aos alunos.
- Acompanhar o cumprimento das medidas e consultar o histórico individual dos alunos.
- Gerir contactos com encarregados de educação.
- Agendar e gerir reuniões.
- Receber lembretes de reuniões e consultar notificações.
- Gerar resumos de ocorrências por turma, limitados ao seu turno.
- Consultar indicadores de cumprimento das medidas e listar medidas em atraso.
- Pesquisar e filtrar listas para localizar alunos e registos.

**Classificação das funcionalidades:** A gestão de turmas, alunos, ocorrências, intervenientes, medidas e histórico integra o Produto Mínimo. A gestão de encarregados, contactos, reuniões, notificações, relatórios e indicadores inclui funcionalidades Extra, conforme a classificação dos requisitos.

## 2. Regras de acesso e permissões

O acesso às funcionalidades da aplicação é determinado pelo perfil atribuído a cada utilizador.

- O Director possui permissões de administração dos utilizadores e da estrutura escolar.
- O Coordenador só pode consultar e gerir informações pertencentes ao turno que lhe foi atribuído.
- Cada Coordenador pode estar associado a apenas um turno.
- As funcionalidades apresentadas devem respeitar o perfil do utilizador autenticado.
- O servidor deve validar as permissões, não sendo suficiente ocultar funcionalidades na interface.
- Um utilizador sem autorização não pode aceder directamente a funcionalidades ou dados de outro perfil ou turno.

## 3. Outros envolvidos (sem conta ou perfil)

Além dos actores que utilizam directamente a aplicação, existem outras pessoas que podem surgir nos registos escolares e disciplinares.

Estas pessoas **não utilizam directamente a aplicação, não possuem conta e não têm perfil de acesso**.

| Envolvido | Participação nos registos |
|---|---|
| Alunos | São os principais intervenientes nos registos escolares e nas ocorrências. |
| Encarregados de educação | São registados como responsáveis pelos alunos e contactos associados. |
| Professores | Podem ser identificados como intervenientes ou testemunhas de ocorrências. |
| Funcionários | Podem ser identificados como intervenientes ou testemunhas de ocorrências. |

A identificação destas pessoas nos registos não lhes concede permissões para iniciar sessão ou executar operações na aplicação.

## 4. Justificação dos perfis

A definição dos perfis Director e Coordenador de Turno foi proposta para separar as responsabilidades administrativas das responsabilidades operacionais.

O Director gere os utilizadores e a estrutura escolar, enquanto o Coordenador acompanha os alunos, as turmas e as ocorrências do turno que lhe foi atribuído.

Esta separação permite limitar o acesso às informações de acordo com as responsabilidades de cada utilizador e preservar a organização dos dados da instituição.

A inclusão do perfil Director também permite disponibilizar uma visão global dos resumos de ocorrências por turma e por turno, enquanto o Coordenador continua a gerar os resumos relativos ao seu próprio turno.

## 5. Relação com os requisitos

A definição dos actores e perfis está relacionada principalmente com os seguintes requisitos funcionais:

- **RF01:** Autenticação dos utilizadores.
- **RF02 e RF03:** Gestão de utilizadores e atribuição de perfis.
- **RF04:** Associação do Coordenador a um turno.
- **RF05:** Restrição das funcionalidades e dos dados de acordo com o perfil.
- **RF23:** Resumo de ocorrências por turma para o Coordenador.
- **RF24:** Resumo de ocorrências por turma e turno para o Director.

Os restantes requisitos funcionais complementam as responsabilidades atribuídas a cada perfil.

