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

*[Inserir aqui a captura de ecrã da página de Login]*