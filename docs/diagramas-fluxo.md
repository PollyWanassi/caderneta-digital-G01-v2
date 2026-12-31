# Diagramas de fluxo: login e registo de ocorrência

Mostram o percurso entre o ecrã, o servidor e a base de dados, tal como está no código.

## 1. Login

Código: `frontend/login.html`, `AuthController`, `UtilizadorDaoSQLite`, `HashSenha`, `GestorSessoes`.

```mermaid
sequenceDiagram
    actor U as Utilizador
    participant E as Ecrã (login.html, api.js)
    participant C as AuthController
    participant D as UtilizadorDaoSQLite
    participant BD as SQLite
    participant S as GestorSessoes (memória)

    U->>E: Escreve utilizador e palavra-passe
    E->>C: POST /api/login (username, senha)

    alt Algum campo vazio
        C-->>E: 400 e mensagem de erro
    else Campos preenchidos
        C->>D: buscarPorUsername(username)
        D->>BD: SELECT em utilizador (LEFT JOIN turno)
        BD-->>D: Utilizador ou nada
        D-->>C: Optional com o utilizador

        Note over C: HashSenha.verificar (BCrypt). Se o utilizador não existe,<br/>compara com um hash falso para demorar o mesmo

        alt Não existe, palavra-passe errada ou conta inactiva
            C-->>E: 401 com a mesma mensagem nos três casos
            E-->>U: Mostra o erro
        else Credenciais válidas
            C->>S: criar(utilizador)
            S-->>C: Sessão com token
            C-->>E: 200, cookie sessao (HttpOnly, SameSite=Strict) e dados em JSON
            E->>E: Abre a página inicial (/)
            E->>C: GET /api/eu (com o cookie)
            C->>S: obter(token)
            S-->>C: Sessão renovada
            C-->>E: Perfil, turnoId e deveAlterarSenha
            alt deveAlterarSenha
                E-->>U: Abre alterar-senha.html
            else
                E-->>U: Mostra o menu do perfil
            end
        end
    end
```

A sessão expira após 30 minutos sem actividade e perde-se se o servidor reiniciar.

## 2. Registo de ocorrência

Código: `pages/ocorrencias.html`, `js/ocorrencias.js`, `OcorrenciaController`, `OcorrenciaService`, `AlunoDaoSQLite`, `OcorrenciaDaoSQLite`.

```mermaid
sequenceDiagram
    actor U as Coordenador
    participant E as Ecrã (ocorrencias.js)
    participant C as OcorrenciaController
    participant A as Autenticacao
    participant V as OcorrenciaService
    participant D as DAO (Aluno e Ocorrencia)
    participant BD as SQLite

    U->>E: Abre a página
    E->>C: GET /api/eu (respondido pelo AuthController)
    C-->>E: Perfil e turnoId
    E->>C: GET /api/alunos?turnoId=... (respondido pelo AlunoController)
    C-->>E: Alunos activos do turno

    U->>E: Preenche os dados, escolhe papéis e guarda
    E->>E: validar() os campos obrigatórios
    Note over E: Se houver erros, marca os campos e não envia

    E->>C: POST /api/ocorrencias (formulário, aluno_id=PAPEL)
    C->>A: exigir(pedido)
    A-->>C: Sessão, ou resposta 401/403
    Note over C: Só o perfil COORDENADOR avança (senão 403).<br/>Quem regista vem da sessão, não do formulário

    C->>V: registar(dados, utilizadorId, turnoId, papéis)
    V->>V: Valida data, hora, local, tipo, gravidade e descrição

    opt Há alunos seleccionados
        V->>D: listarPorTurno(turnoId)
        D->>BD: SELECT de alunos activos do turno
        BD-->>V: Alunos permitidos
        V->>V: Confirma cada aluno e o papel (AUTOR, VITIMA, OUTRO)
    end

    alt Dados inválidos
        V-->>C: ValidacaoException
        C-->>E: 400 com o campo e a mensagem
        E-->>U: Mostra o erro
    else Dados válidos
        V->>D: guardar(ocorrencia)
        Note over D,BD: Uma só transacção
        D->>BD: INSERT em ocorrencia (RETURNING id)
        BD-->>D: id
        loop Por cada aluno
            D->>BD: INSERT em ocorrencia_aluno
        end
        D->>BD: COMMIT
        D-->>V: Ocorrência com id
        V-->>C: Ocorrência
        C-->>E: 201 «Ocorrência registada»
        E-->>U: Mostra a mensagem e limpa o formulário
    end
```

Uma falha na base de dados antes do `COMMIT` não grava nada e devolve 500.
