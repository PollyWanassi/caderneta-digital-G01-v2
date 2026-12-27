# Modelo de Dados (ER) — Caderneta Digital

## 1. Descrição

Este documento apresenta a versão final do Modelo Entidade-Relacionamento (ER) da Caderneta Digital do Coordenador.

O modelo representa a estrutura da base de dados do projecto, incluindo as entidades, os seus atributos, as chaves primárias (PK), as chaves estrangeiras (FK), as relações entre as entidades e as principais restrições de integridade.

O diagrama foi actualizado para corresponder à estrutura definida no ficheiro `schema.sql`, garantindo a consistência entre o modelo de dados e a implementação da base de dados SQLite.

## 2. Diagrama Entidade-Relacionamento

```mermaid
erDiagram

    UTILIZADOR {
        int id PK
        string nome
        string username UK
        string hash_palavra_passe
        string perfil
        int activo
    }

    TURNO {
        int id PK
        string nome UK
        int coordenador_id FK, UK
    }

    CURSO {
        int id PK
        string nome UK
    }

    CLASSE {
        int id PK
        string nome UK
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
        string numero_processo UK
        string data_nascimento
        string contacto
        int turma_id FK
    }

    OCORRENCIA {
        int id PK
        string data_hora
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
        string data_decisao
        string prazo
        string estado
        string data_cumprimento
    }

    TURNO ||--o{ TURMA : possui
    UTILIZADOR o|--o| TURNO : coordena

    CURSO ||--o{ TURMA : organiza
    CLASSE ||--o{ TURMA : classifica

    TURMA ||--o{ ALUNO : contem

    UTILIZADOR ||--o{ OCORRENCIA : regista

    OCORRENCIA ||--o{ OCORRENCIA_ALUNO : envolve
    ALUNO ||--o{ OCORRENCIA_ALUNO : participa

    OCORRENCIA ||--o{ INTERVENIENTE : possui
    OCORRENCIA_ALUNO ||--o{ MEDIDA : origina
```

## 3. Descrição das relações

- **Turno e Turma:** Um turno pode possuir várias turmas, mas cada turma pertence a um único turno.
- **Utilizador e Turno:** Um utilizador com perfil de COORDENADOR pode estar associado a, no máximo, um turno. Cada turno pode ter, no máximo, um coordenador. A associação é opcional.
- **Curso e Turma:** Um curso pode estar associado a várias turmas, mas cada turma pertence a um único curso.
- **Classe e Turma:** Uma classe pode estar associada a várias turmas, mas cada turma pertence a uma única classe.
- **Turma e Aluno:** Uma turma pode conter vários alunos, mas cada aluno está associado a uma única turma.
- **Utilizador e Ocorrência:** Um utilizador pode registar várias ocorrências, mas cada ocorrência é registada por um único utilizador.
- **Ocorrência e Aluno:** Uma ocorrência pode envolver vários alunos e um aluno pode participar em várias ocorrências. Esta relação N:N é representada pela tabela `ocorrencia_aluno`.
- **Ocorrência e Interveniente:** Uma ocorrência pode possuir vários intervenientes, mas cada registo de interveniente está associado a uma única ocorrência.
- **Ocorrência-Aluno e Medida:** Uma associação entre uma ocorrência e um aluno pode originar várias medidas. Cada medida está associada a uma única associação entre ocorrência e aluno, através de uma chave estrangeira composta por `ocorrencia_id` e `aluno_id`.

## 4. Chaves primárias e estrangeiras

As chaves primárias (PK) identificam de forma única cada registo de uma tabela.

As chaves estrangeiras (FK) estabelecem ligações entre tabelas, garantindo a integridade referencial da base de dados.

No modelo, destacam-se as seguintes situações:

- Cada entidade possui uma chave primária identificada pelo respectivo campo `id`, excepto a tabela `ocorrencia_aluno`.
- Na tabela `ocorrencia_aluno`, a chave primária é composta por `ocorrencia_id` e `aluno_id`, garantindo que a associação entre uma ocorrência e um aluno seja única.
- Na tabela `medida`, os campos `ocorrencia_id` e `aluno_id` formam conjuntamente uma chave estrangeira que referencia a chave primária composta da tabela `ocorrencia_aluno`.
- A tabela `turno` possui o campo `coordenador_id` como chave estrangeira opcional, que referencia a tabela `utilizador`. Este campo também possui a restrição `UNIQUE`, impedindo que o mesmo utilizador seja associado a mais de um turno.
- A tabela `turma` possui as chaves estrangeiras `turno_id`, `curso_id` e `classe_id`.
- A tabela `aluno` possui `turma_id` como chave estrangeira.
- A tabela `ocorrencia` possui `registada_por` como chave estrangeira para identificar o utilizador responsável pelo registo.
- A tabela `interveniente` possui `ocorrencia_id` como chave estrangeira.

## 5. Restrições de integridade

A base de dados implementa restrições para garantir a consistência e a integridade dos dados:

- Os nomes de turnos, cursos e classes são obrigatórios e únicos.
- O nome de utilizador (`username`) é obrigatório e único.
- O número de processo do aluno é obrigatório e único.
- O perfil do utilizador só pode assumir os valores `DIRECTOR` ou `COORDENADOR`.
- O campo `activo` aceita apenas os valores `0` ou `1`.
- O campo `coordenador_id` da tabela `turno` é opcional e único, permitindo que um turno tenha, no máximo, um coordenador e impedindo que o mesmo utilizador seja associado a vários turnos.
- Os triggers validam que apenas utilizadores com perfil `COORDENADOR` sejam associados aos turnos.
- Um trigger impede a alteração do perfil de um coordenador associado a um turno para `DIRECTOR`.
- A combinação de nome, ano lectivo, turno, curso e classe identifica uma turma de forma única.
- As chaves estrangeiras utilizam a restrição `ON DELETE RESTRICT`, impedindo a eliminação de registos que estejam referenciados por outros registos.
- Os campos obrigatórios são definidos com a restrição `NOT NULL`.

## 6. Relação com as histórias de utilizador

O modelo foi elaborado considerando as funcionalidades previstas para o produto mínimo:

- **Gestão de utilizadores:** permite armazenar os dados de acesso e os perfis dos utilizadores, distinguindo directores e coordenadores.
- **Gestão de turnos:** permite registar e organizar os turnos, associando opcionalmente um coordenador a cada turno.
- **Gestão de cursos e classes:** permite organizar a estrutura escolar.
- **Gestão de turmas e alunos:** permite associar os alunos às respectivas turmas e organizar a estrutura académica.
- **Registo de ocorrências:** permite guardar os acontecimentos e identificar o utilizador responsável pelo registo.
- **Associação de vários alunos:** permite associar vários alunos à mesma ocorrência e indicar o papel de cada um.
- **Gestão de intervenientes:** permite registar testemunhas, professores e funcionários relacionados com uma ocorrência.
- **Acompanhamento de medidas:** permite registar as medidas aplicadas aos alunos associados às ocorrências e acompanhar o seu estado de cumprimento.

## 7. Correspondência com a base de dados

O modelo Entidade-Relacionamento foi comparado com o ficheiro `schema.sql`, que define a estrutura da base de dados SQLite.

A versão final contempla as dez tabelas existentes no esquema:

1. `utilizador`
2. `turno`
3. `curso`
4. `classe`
5. `turma`
6. `aluno`
7. `ocorrencia`
8. `ocorrencia_aluno`
9. `interveniente`
10. `medida`

Foram alinhados os nomes dos atributos, as chaves primárias, as chaves estrangeiras e as relações entre as entidades, incluindo a associação opcional entre utilizadores e turnos através de `coordenador_id`, a restrição `UNIQUE` desse campo e a chave estrangeira composta da tabela `medida`.

O esquema inclui ainda três triggers para validar a associação dos coordenadores aos turnos e proteger o perfil dos coordenadores já associados.

Desta forma, o modelo ER representa a estrutura definida no `schema.sql` e constitui a versão final do modelo de dados da Caderneta Digital do Coordenador.