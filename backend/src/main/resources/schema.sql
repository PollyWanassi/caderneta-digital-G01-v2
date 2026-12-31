
-- =====================================================
-- CADERNETA DIGITAL DO COORDENADOR
-- Base de dados: SQLite
-- Ficheiro: schema.sql
-- =====================================================

PRAGMA foreign_keys = ON;

-- =====================================================
-- 1. TABELA: UTILIZADOR
-- =====================================================

CREATE TABLE IF NOT EXISTS utilizador (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nome TEXT NOT NULL,
    username TEXT NOT NULL UNIQUE,
    hash_palavra_passe TEXT NOT NULL,
    perfil TEXT NOT NULL
        CHECK (perfil IN ('DIRECTOR', 'COORDENADOR')),
    activo INTEGER NOT NULL DEFAULT 1
        CHECK (activo IN (0, 1)),
    deve_alterar_senha INTEGER NOT NULL DEFAULT 0
        CHECK (deve_alterar_senha IN (0, 1)),
    activo INTEGER NOT NULL DEFAULT 1
        CHECK (activo IN (0, 1)),
    turno_id INTEGER,

    FOREIGN KEY (turno_id)
        REFERENCES turno(id)
        ON DELETE RESTRICT

        CHECK (deve_alterar_senha IN (0, 1))
);

-- =====================================================
-- 2. TABELA: TURNO
-- =====================================================

CREATE TABLE IF NOT EXISTS turno (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nome TEXT NOT NULL UNIQUE,
    coordenador_id INTEGER UNIQUE,

    FOREIGN KEY (coordenador_id)
        REFERENCES utilizador(id)
        ON DELETE RESTRICT
);

-- =====================================================
-- 3. TABELA: CURSO
-- =====================================================

CREATE TABLE IF NOT EXISTS curso (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nome TEXT NOT NULL UNIQUE
);

-- =====================================================
-- 4. TABELA: CLASSE
-- =====================================================

CREATE TABLE IF NOT EXISTS classe (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nome TEXT NOT NULL UNIQUE
);

-- =====================================================
-- 5. TABELA: TURMA
-- =====================================================

CREATE TABLE IF NOT EXISTS turma (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nome TEXT NOT NULL,
    ano_lectivo TEXT NOT NULL,
    turno_id INTEGER NOT NULL,
    curso_id INTEGER NOT NULL,
    classe_id INTEGER NOT NULL,

    FOREIGN KEY (turno_id)
        REFERENCES turno(id)
        ON DELETE RESTRICT,

    FOREIGN KEY (curso_id)
        REFERENCES curso(id)
        ON DELETE RESTRICT,

    FOREIGN KEY (classe_id)
        REFERENCES classe(id)
        ON DELETE RESTRICT,

    UNIQUE (nome, ano_lectivo, turno_id, curso_id, classe_id)
);

-- =====================================================
-- 6. TABELA: ALUNO
-- =====================================================

CREATE TABLE IF NOT EXISTS aluno (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nome TEXT NOT NULL,
    numero_processo TEXT NOT NULL UNIQUE,
    data_nascimento TEXT NOT NULL,
    sexo TEXT NOT NULL,
    contacto TEXT NOT NULL,
    turma_id INTEGER,
    activo INTEGER NOT NULL DEFAULT 1
        CHECK (activo IN (0, 1)),

    FOREIGN KEY (turma_id)
        REFERENCES turma(id)
        ON DELETE RESTRICT
);

-- =====================================================
-- 7. TABELA: OCORRENCIA
-- =====================================================

CREATE TABLE IF NOT EXISTS ocorrencia (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    data_hora TEXT NOT NULL,
    local TEXT NOT NULL,
    tipo TEXT NOT NULL
        CHECK (tipo IN ('INDISCIPLINA', 'AGRESSAO', 'ATRASO', 'FALTA', 'DANO_MATERIAL', 'OUTRO')),
    gravidade TEXT NOT NULL
        CHECK (gravidade IN ('LEVE', 'MODERADA', 'GRAVE')),
    descricao TEXT NOT NULL,
    registada_por INTEGER NOT NULL,

    FOREIGN KEY (registada_por)
        REFERENCES utilizador(id)
        ON DELETE RESTRICT
);

-- =====================================================
-- 8. TABELA: OCORRENCIA_ALUNO
-- =====================================================

CREATE TABLE IF NOT EXISTS ocorrencia_aluno (
    ocorrencia_id INTEGER NOT NULL,
    aluno_id INTEGER NOT NULL,
    papel TEXT NOT NULL
        CHECK (papel IN ('AUTOR', 'VITIMA', 'OUTRO')),

    PRIMARY KEY (ocorrencia_id, aluno_id),

    FOREIGN KEY (ocorrencia_id)
        REFERENCES ocorrencia(id)
        ON DELETE RESTRICT,

    FOREIGN KEY (aluno_id)
        REFERENCES aluno(id)
        ON DELETE RESTRICT
);

-- =====================================================
-- 9. TABELA: INTERVENIENTE
-- =====================================================

CREATE TABLE IF NOT EXISTS interveniente (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    ocorrencia_id INTEGER NOT NULL,
    nome TEXT NOT NULL,
    tipo TEXT NOT NULL,
    observacao TEXT,

    FOREIGN KEY (ocorrencia_id)
        REFERENCES ocorrencia(id)
        ON DELETE RESTRICT
);

-- =====================================================
-- 10. TABELA: MEDIDA
-- =====================================================

CREATE TABLE IF NOT EXISTS medida (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    ocorrencia_id INTEGER NOT NULL,
    aluno_id INTEGER NOT NULL,
    descricao TEXT NOT NULL,
    decisao TEXT NOT NULL,
    data_decisao TEXT NOT NULL,
    prazo TEXT NOT NULL,
    estado TEXT NOT NULL,
    data_cumprimento TEXT,

    FOREIGN KEY (ocorrencia_id, aluno_id)
        REFERENCES ocorrencia_aluno(ocorrencia_id, aluno_id)
        ON DELETE RESTRICT
);


-- =====================================================
-- 11. TRIGGERS: VALIDAR COORDENADOR DO TURNO
-- =====================================================

-- Impede associar um utilizador que não seja COORDENADOR.

CREATE TRIGGER IF NOT EXISTS validar_coordenador_turno_insert
BEFORE INSERT ON turno
WHEN NEW.coordenador_id IS NOT NULL
AND NOT EXISTS (
    SELECT 1
    FROM utilizador
    WHERE id = NEW.coordenador_id
      AND perfil = 'COORDENADOR'
)
BEGIN
    SELECT RAISE(ABORT, 'O utilizador seleccionado não tem perfil de COORDENADOR.');
END;

CREATE TRIGGER IF NOT EXISTS validar_coordenador_turno_update
BEFORE UPDATE OF coordenador_id ON turno
WHEN NEW.coordenador_id IS NOT NULL
AND NOT EXISTS (
    SELECT 1
    FROM utilizador
    WHERE id = NEW.coordenador_id
      AND perfil = 'COORDENADOR'
)
BEGIN
    SELECT RAISE(ABORT, 'O utilizador seleccionado não tem perfil de COORDENADOR.');
END;

-- Impede alterar o perfil de um coordenador que esteja
-- associado a um turno para DIRECTOR.

CREATE TRIGGER IF NOT EXISTS proteger_perfil_coordenador
BEFORE UPDATE OF perfil ON utilizador
WHEN NEW.perfil <> 'COORDENADOR'
AND EXISTS (
    SELECT 1
    FROM turno
    WHERE coordenador_id = OLD.id
)
BEGIN
    SELECT RAISE(ABORT, 'Este utilizador está associado a um turno como coordenador.');
END;

-- Impede eliminar um turno que tem coordenador.

CREATE TRIGGER IF NOT EXISTS proteger_turno_com_coordenador
BEFORE DELETE ON turno
WHEN OLD.coordenador_id IS NOT NULL
BEGIN
    SELECT RAISE(ABORT, 'Este turno tem um coordenador associado.');
END;

-- =====================================================
-- ÍNDICES PARA MELHORAR AS CONSULTAS
-- =====================================================

CREATE INDEX IF NOT EXISTS idx_turma_turno
ON turma(turno_id);

CREATE INDEX IF NOT EXISTS idx_turma_curso
ON turma(curso_id);

CREATE INDEX IF NOT EXISTS idx_turma_classe
ON turma(classe_id);

CREATE INDEX IF NOT EXISTS idx_aluno_turma
ON aluno(turma_id);

CREATE INDEX IF NOT EXISTS idx_ocorrencia_utilizador
ON ocorrencia(registada_por);

CREATE INDEX IF NOT EXISTS idx_ocorrencia_data
ON ocorrencia(data_hora);

CREATE INDEX IF NOT EXISTS idx_ocorrencia_aluno_aluno
ON ocorrencia_aluno(aluno_id);

CREATE INDEX IF NOT EXISTS idx_interveniente_ocorrencia
ON interveniente(ocorrencia_id);

CREATE INDEX IF NOT EXISTS idx_medida_aluno
ON medida(aluno_id);

CREATE INDEX IF NOT EXISTS idx_medida_ocorrencia
ON medida(ocorrencia_id);
