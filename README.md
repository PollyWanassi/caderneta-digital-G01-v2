# caderneta-digital-G01-v2
Caderneta Digital do Coordenador de Turno · ES I · ISPTEC

## Como executar

### Requisitos

- **JDK 17 ou superior**
- **Maven**
- Um navegador de Internet

Para verificar as versões instaladas:

```bash
java -version
mvn -version
```

### Estrutura das pastas

```text
caderneta-digital-G01-v2/
├── backend/
│   ├── pom.xml
│   └── src/
│       └── main/
│           ├── java/
│           │   └── ao/isptec/caderneta/
│           │       ├── controller/
│           │       ├── dao/
│           │       ├── exception/
│           │       ├── model/
│           │       ├── security/
│           │       ├── service/
│           │       └── util/
│           └── resources/
│               └── schema.sql
├── frontend/
│   ├── css/
│   ├── js/
│   ├── pages/
│   └── index.html
├── docs/
└── README.md
```

- `backend/`: código Java da aplicação.
- `frontend/`: páginas HTML, CSS e JavaScript.
- `docs/`: documentação, protótipos e diagramas.
- `schema.sql`: estrutura inicial da base de dados.
- `pom.xml`: configuração do Maven e dependências do projecto.

### Compilação e execução

Entrar na pasta do backend:

cd backend

Compilar o projecto:

mvn clean compile

Executar a aplicação:


mvn exec:java

Também é possível compilar e executar directamente:

mvn compile exec:java

Depois de iniciar o servidor, abrir no navegador:

http://localhost:7070

A aplicação disponibiliza o frontend através do próprio servidor Java. Não é necessário abrir os ficheiros HTML directamente.

### Base de dados

O projecto utiliza **SQLite**. O esquema da base de dados encontra-se em:

backend/src/main/resources/schema.sql

A base de dados é inicializada automaticamente quando a aplicação é executada.

### Teste numa máquina limpa

Para validar que o projecto pode ser executado apenas com as instruções deste README, outro membro do grupo deverá testar o projecto numa máquina que não tenha as configurações utilizadas durante o desenvolvimento.

O teste deve confirmar que é possível:

1. Instalar o JDK e o Maven.
2. Obter o projecto a partir do repositório.
3. Entrar na pasta `backend`.
4. Executar `mvn clean compile`.
5. Executar `mvn exec:java`.
6. Abrir `http://localhost:7070` no navegador.
7. Iniciar sessão e utilizar a aplicação sem configurações adicionais.

Caso seja necessária alguma configuração adicional, esta deverá ser acrescentada ao README.

## Visualização dos Protótipos

Para visualizar os protótipos da interface:

1. Aceder ao [Draw.io (diagrams.net)](https://app.diagrams.net/).
2. Seleccionar a opção **Open from** e, em seguida, **Device**.
3. Escolher o ficheiro `Prototipos_caderneta_digital.xml` da pasta `docs/`.
4. Os protótipos serão apresentados na ferramenta, podendo também ser editados.

**Nota:** Não é necessário instalar qualquer programa, uma vez que o Draw.io pode ser utilizado directamente no navegador.

## Visualização do Diagrama de Classes

Para visualizar o diagrama de classes:

1. Aceder ao [Draw.io (diagrams.net)](https://app.diagrams.net/).
2. Seleccionar a opção **Open from** e, em seguida, **Device**.
3. Escolher o ficheiro `Diagrama_Classes_Caderneta_Digital.xml` da pasta `docs/`.
4. O diagrama será apresentado na ferramenta, podendo também ser editado.

**Nota:** Não é necessário instalar qualquer programa, uma vez que o Draw.io pode ser utilizado directamente no navegador.

## Manual do Utilizador

### 1. Aceder à aplicação (Login)

Para utilizar a Caderneta Digital do Coordenador, o utilizador deve iniciar sessão com as suas credenciais de acesso.

**Passos para iniciar sessão:**

1. Abrir o navegador de Internet.
2. Aceder ao endereço `http://localhost:7070/login.html`.
3. Na página inicial, localizar o campo **Nome de utilizador**.
4. Introduzir o nome de utilizador fornecido.
5. No campo **Palavra-passe**, introduzir a palavra-passe correspondente.
6. Clicar no botão **Iniciar sessão**.
7. Após a autenticação, o sistema apresenta a página principal da aplicação, de acordo com o perfil do utilizador.

**Nota:** Os dados de acesso são fornecidos pelo responsável pela gestão dos utilizadores.

**Figura 1 – Página de início de sessão**

*![alt text](image-3.png)*

### 2. Estrutura escolar

A estrutura escolar permite organizar as informações da instituição através de turnos, cursos e classes. Estes elementos são utilizados na criação e organização das turmas.

**2.1. Consultar os turnos**

Os turnos representam os períodos em que as actividades escolares são realizadas.

**Passos para consultar os turnos:**

1. Iniciar sessão na aplicação com o perfil autorizado.
2. No menu principal, seleccionar a opção **Turnos**.
3. O sistema apresenta a lista dos turnos registados.
4. Consultar os nomes dos turnos apresentados.

**Figura 2 – Lista de turnos**

*![alt text](image.png)*

**2.2. Consultar os cursos**

Os cursos representam as diferentes formações disponibilizadas pela instituição.

**Passos para consultar os cursos:**

1. No menu principal, seleccionar a opção **Cursos**.
2. O sistema apresenta a lista dos cursos registados.
3. Para adicionar um curso, seleccionar a opção de registo.
4. Introduzir o nome do curso.
5. Guardar o registo.
6. Para consultar um curso, localizar o respectivo nome na lista.

**Figura 3 – Lista de cursos**

*![alt text](image-1.png)*

**2.3. Consultar as classes**

As classes representam os níveis de ensino associados à organização das turmas.

**Passos para consultar as classes:**

1. No menu principal, seleccionar a opção **Classes**.
2. O sistema apresenta a lista das classes registadas.
3. Para adicionar uma classe, seleccionar a opção de registo.
4. Introduzir o nome da classe.
5. Guardar o registo.
6. Consultar a classe na lista apresentada.

**Figura 4 – Lista de classes**

*![alt text](image-2.png)*

**Nota:** A gestão dos elementos da estrutura escolar depende das permissões atribuídas ao perfil do utilizador. O director dispõe das funções de administração, enquanto o coordenador trabalha com a estrutura do seu turno.

### 3. Gestão de turmas

A área de gestão de turmas permite ao utilizador registar, consultar, editar e eliminar turmas associadas ao seu turno.

**3.1. Registar uma turma**

Para registar uma nova turma, seguir os seguintes passos:

1. No menu principal, seleccionar a opção Gestão de **Turmas**.
2. Na área **Registar Turma**, preencher o campo **Nome da turma**.
3. Indicar o **Ano lectivo** correspondente.
4. No campo **Curso**, seleccionar o curso pretendido.
5. No campo **Classe**, seleccionar a classe correspondente.
6. Confirmar o registo através da opção apresentada no formulário.

**Figura 5 – Formulário de registo de turma**

*![alt text](<Captura de ecrã 2026-12-31 084808.png>)*

**3.2. Consultar as turmas**

Na secção **Turmas do meu turno**, o sistema apresenta as turmas associadas ao turno do utilizador.

A tabela apresenta as seguintes informações:

- **ID:** identificador da turma.
- **Nome:** nome atribuído à turma.
- **Ano lectivo:** ano lectivo da turma.
- **Curso:** curso ao qual a turma pertence.
- **Classe:** classe correspondente.
- **Acções:** opções disponíveis para gerir a turma.

**3.3. Editar uma turma**

Para alterar os dados de uma turma:

1. Localizar a turma na tabela **Turmas do meu turno**.
2. Na coluna **Acções**, seleccionar a opção **Editar**.
3. Alterar os dados pretendidos.
4. Confirmar as alterações através da opção apresentada no formulário.

**3.4. Eliminar uma turma**

Para eliminar uma turma:

1. Localizar a turma que pretende eliminar.
2. Na coluna **Acções**, seleccionar a opção **Eliminar**.
3. Confirmar a operação, caso o sistema solicite confirmação.

**Nota importante:** O sistema não permite eliminar turmas que estejam em uso. Esta restrição protege os dados escolares associados à turma e evita a eliminação de informações necessárias ao funcionamento da aplicação.
# Gestão de Alunos

## Registar Aluno

- Número de processo
- Nome completo
- Data de nascimento
- Sexo
- Contacto
- Turma

## Alunos registados

Apresentar uma tabela com todos os alunos registados, contendo os seguintes atributos:

| Nº de processo | Nome completo | Data de nascimento | Sexo | Contacto | Turma | Acções |
|---|---|---|---|---|---|---|
|  |  |  |  |  |  | Editar · Eliminar |

### Funcionalidades

- **Novo aluno:** permitir registar um novo aluno.
- **Editar:** permitir actualizar os dados de um aluno já registado.
- **Eliminar:** permitir eliminar um aluno, mediante confirmação.
- **Listar:** apresentar todos os alunos registados com os respectivos atributos.
- **Validação:** impedir a eliminação de alunos associados a outros registos que comprometam a integridade dos dados, apresentando uma mensagem explicativa.