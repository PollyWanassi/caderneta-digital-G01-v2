
# Modelo de Dados (ER) — Caderneta Digital

## 1. Descrição

Este diagrama representa a estrutura da base de dados da Caderneta Digital do Coordenador. Apresenta as entidades do produto mínimo, os seus atributos, as chaves primárias (PK), as chaves estrangeiras (FK) e as relações entre as entidades.

## 2. Diagrama Entidade-Relacionamento

```mermaid
erDiagram

    UTILIZADOR {
        int id PK
        string nome
        string username_email
        string hash_palavra_passe
        string perfil
        boolean activo
    }

    TURNO {
        int id PK
        string nome
    }

    CURSO {
        int id PK
        string nome
    }

    CLASSE {
        int id PK
        string nome
    }

    TURMA {
        int id PK
        string nome
        string ano_lectivo
        int turno_id FK
        int curso_id FK
        int classe_id FK
    }

    ALUNO {
        int id PK
        string nome
        string numero_processo
        date data_nascimento
        string contacto
        int turma_id FK
    }

    OCORRENCIA {
        int id PK
        datetime data_hora
        string local
        string tipo
        string gravidade
        string descricao
        int registada_por FK
    }

    OCORRENCIA_ALUNO {
        int ocorrencia_id PK, FK
        int aluno_id PK, FK
        string papel
    }

    INTERVENIENTE {
        int id PK
        int ocorrencia_id FK
        string nome
        string tipo
        string observacao
    }

    MEDIDA {
        int id PK
        int ocorrencia_id FK
        int aluno_id FK
        string descricao
        date data_decisao
        date prazo
        string estado
        date data_cumprimento
    }

    TURNO ||--o{ TURMA : possui
    CURSO ||--o{ TURMA : organiza
    CLASSE ||--o{ TURMA : classifica
    TURMA ||--o{ ALUNO : contem

    UTILIZADOR ||--o{ OCORRENCIA : regista

    OCORRENCIA ||--o{ OCORRENCIA_ALUNO : envolve
    ALUNO ||--o{ OCORRENCIA_ALUNO : participa

    OCORRENCIA ||--o{ INTERVENIENTE : possui
    OCORRENCIA ||--o{ MEDIDA : origina
    ALUNO ||--o{ MEDIDA : recebe
```

## 3. Descrição das relações

- Um turno pode possuir várias turmas, mas cada turma pertence a um único turno.
- Um curso pode estar associado a várias turmas, mas cada turma pertence a um único curso.
- Uma classe pode estar associada a várias turmas, mas cada turma pertence a uma única classe.
- Uma turma pode conter vários alunos, mas cada aluno está associado a uma turma.
- Um utilizador pode registar várias ocorrências, mas cada ocorrência é registada por um único utilizador.
- Uma ocorrência pode envolver vários alunos e um aluno pode participar em várias ocorrências. Esta relação N-N é representada pela tabela `ocorrencia_aluno`.
- Uma ocorrência pode possuir vários intervenientes, mas cada interveniente está associado a uma ocorrência.
- Uma ocorrência pode originar várias medidas e um aluno pode receber várias medidas.

## 4. Chaves primárias e estrangeiras

As chaves primárias (PK) identificam de forma única cada registo de uma tabela.

As chaves estrangeiras (FK) estabelecem ligações entre tabelas, garantindo a integridade referencial da base de dados.

Na tabela `ocorrencia_aluno`, a chave primária é composta por `ocorrencia_id` e `aluno_id`, porque a associação entre uma ocorrência e um aluno deve ser única.

## 5. Relação com as histórias de utilizador

O modelo foi elaborado considerando as funcionalidades previstas para o produto mínimo:

- Gestão de utilizadores: permite armazenar os dados de acesso e os perfis dos utilizadores.
- Gestão de turnos, cursos e classes: permite organizar a estrutura escolar.
- Gestão de turmas e alunos: permite associar os alunos às respectivas turmas.
- Registo de ocorrências: permite guardar os acontecimentos e identificar o utilizador responsável pelo registo.
- Associação de vários alunos: permite associar vários alunos à mesma ocorrência e indicar o papel de cada um.
- Gestão de intervenientes: permite registar testemunhas, professores e funcionários relacionados com uma ocorrência.
- Acompanhamento de medidas: permite registar as medidas aplicadas aos alunos e acompanhar o seu estado de cumprimento.