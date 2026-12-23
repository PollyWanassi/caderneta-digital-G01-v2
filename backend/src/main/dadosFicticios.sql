
-- =====================================================
-- CADERNETA DIGITAL DO COORDENADOR DE TURNO
-- Script: dados-ficticios.sql
-- Base de dados: SQLite
-- =====================================================

PRAGMA foreign_keys = ON;

BEGIN TRANSACTION;

-- =====================================================
-- 1. TURNOS
-- Representam os periodos de funcionamento da escola.
-- =====================================================

INSERT OR IGNORE INTO turno (nome) VALUES
('Manhã'),
('Tarde');

-- =====================================================
-- 2. CURSOS
-- Representam as areas de formacao da escola industrial.
-- =====================================================

INSERT OR IGNORE INTO curso (nome) VALUES
('Informática'),
('Electrónica e Telecomunicações'),
('Energia e Instalações Eléctricas');

-- =====================================================
-- 3. CLASSES
-- Representam os niveis de escolaridade.
-- =====================================================

INSERT OR IGNORE INTO classe (nome) VALUES
('10.ª Classe'),
('11.ª Classe'),
('12.ª Classe'),
('13.ª Classe');

-- =====================================================
-- 4. TURMAS
-- Cada turma pertence a um curso, turno e classe.
-- =====================================================

-- Turmas do turno da Manhã

INSERT OR IGNORE INTO turma
(nome, curso_id, turno_id, classe_id)
VALUES
(
    'Turma A',
    (SELECT id FROM curso WHERE nome = 'Informática'),
    (SELECT id FROM turno WHERE nome = 'Manhã'),
    (SELECT id FROM classe WHERE nome = '10.ª Classe')
),
(
    'Turma B',
    (SELECT id FROM curso WHERE nome = 'Informática'),
    (SELECT id FROM turno WHERE nome = 'Manhã'),
    (SELECT id FROM classe WHERE nome = '11.ª Classe')
);

-- Turmas do turno da Tarde

INSERT OR IGNORE INTO turma
(nome, curso_id, turno_id, classe_id)
VALUES
(
    'Turma A',
    (SELECT id FROM curso WHERE nome = 'Electrónica e Telecomunicações'),
    (SELECT id FROM turno WHERE nome = 'Tarde'),
    (SELECT id FROM classe WHERE nome = '10.ª Classe')
),
(
    'Turma B',
    (SELECT id FROM curso WHERE nome = 'Energia e Instalações Eléctricas'),
    (SELECT id FROM turno WHERE nome = 'Tarde'),
    (SELECT id FROM classe WHERE nome = '12.ª Classe')
);

-- =====================================================
-- 5. ALUNOS
-- Todos os dados pessoais abaixo são ficticios.
-- =====================================================

INSERT OR IGNORE INTO aluno
(numero_processo, nome, data_nascimento, BI, contacto)
VALUES
('FIC2026001', 'Ana Isabel Manuel', '2008-03-12', 'AO909123456', '900000001'),
('FIC2026002', 'Carlos Domingos Paulo', '2007-07-21', 'AO909234543', '900000002'),
('FIC2026003', 'Maria Eduarda José', '2008-11-08', 'AO909234456', '900000003'),
('FIC2026004', 'Pedro António Miguel', '2007-01-17', 'AO909369189', '900000004'),
('FIC2026005', 'Joana Filomena André', '2008-05-25', 'AO909333445', '900000005'),
('FIC2026006', 'Mateus Francisco Bento', '2007-09-14', 'AO909990887', '900000006'),
('FIC2026007', 'Rosa Madalena Joaquim', '2007-02-19', 'AO909234540', '900000007'),
('FIC2026008', 'Daniel Alberto Simão', '2006-12-03', 'AO909234500', '900000008');

-- =====================================================
-- 6. ASSOCIACAO ENTRE ALUNOS E TURMAS
-- Cada aluno e associado a uma turma.
-- =====================================================

-- Manhã: Informática - 10.ª Classe

INSERT OR IGNORE INTO aluno_turma (aluno_id, turma_id)
SELECT a.id, t.id
FROM aluno a
CROSS JOIN turma t
WHERE a.numero_processo IN ('FIC2026001', 'FIC2026002')
AND t.nome = 'Turma A'
AND t.turno_id = (SELECT id FROM turno WHERE nome = 'Manhã')
AND t.curso_id = (SELECT id FROM curso WHERE nome = 'Informática')
AND t.classe_id = (SELECT id FROM classe WHERE nome = '10.ª Classe');

-- Manhã: Informática - 11.ª Classe

INSERT OR IGNORE INTO aluno_turma (aluno_id, turma_id)
SELECT a.id, t.id
FROM aluno a
CROSS JOIN turma t
WHERE a.numero_processo IN ('FIC2026003', 'FIC2026004')
AND t.nome = 'Turma B'
AND t.turno_id = (SELECT id FROM turno WHERE nome = 'Manhã')
AND t.curso_id = (SELECT id FROM curso WHERE nome = 'Informática')
AND t.classe_id = (SELECT id FROM classe WHERE nome = '11.ª Classe');

-- Tarde: Electrónica e Telecomunicações - 10.ª Classe

INSERT OR IGNORE INTO aluno_turma (aluno_id, turma_id)
SELECT a.id, t.id
FROM aluno a
CROSS JOIN turma t
WHERE a.numero_processo IN ('FIC2026005', 'FIC2026006')
AND t.nome = 'Turma A'
AND t.turno_id = (SELECT id FROM turno WHERE nome = 'Tarde')
AND t.curso_id = (SELECT id FROM curso WHERE nome = 'Electrónica e Telecomunicações')
AND t.classe_id = (SELECT id FROM classe WHERE nome = '10.ª Classe');

-- Tarde: Energia e Instalações Eléctricas - 12.ª Classe

INSERT OR IGNORE INTO aluno_turma (aluno_id, turma_id)
SELECT a.id, t.id
FROM aluno a
CROSS JOIN turma t
WHERE a.numero_processo IN ('FIC2026007', 'FIC2026008')
AND t.nome = 'Turma B'
AND t.turno_id = (SELECT id FROM turno WHERE nome = 'Tarde')
AND t.curso_id = (SELECT id FROM curso WHERE nome = 'Energia e Instalações Eléctricas')
AND t.classe_id = (SELECT id FROM classe WHERE nome = '12.ª Classe');

-- =====================================================
-- 7. UTILIZADORES
-- Registo de um director e de um coordenador.
-- =====================================================

CREATE TABLE IF NOT EXISTS utilizador (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nome TEXT NOT NULL,
    numero_bi TEXT NOT NULL UNIQUE,
    contacto TEXT NOT NULL,
    email TEXT NOT NULL UNIQUE,
    username TEXT NOT NULL UNIQUE,
    senha TEXT NOT NULL,
    tipo TEXT NOT NULL CHECK (
        tipo IN ('DIRECTOR', 'COORDENADOR')
    ),
    turno_id INTEGER,

    FOREIGN KEY (turno_id) REFERENCES turno(id),

    CHECK (
        (tipo = 'DIRECTOR' AND turno_id IS NULL)
        OR
        (tipo = 'COORDENADOR' AND turno_id IS NOT NULL)
    )
);

-- =====================================================
-- 8. INSERCAO DOS UTILIZADORES
-- Contas ficticias para testes da aplicacao.
-- =====================================================

INSERT OR IGNORE INTO utilizador
(nome, numero_bi, contacto, email, username, senha, tipo, turno_id)
VALUES
(
    'António Manuel Sebastião',
    'AO909345678',
    '900000009',
    'director@caderneta.test',
    'director',
    'Director#2026',
    'DIRECTOR',
    NULL
),
(
    'Isabel Domingos Mateus',
    'AO909456789',
    '900000010',
    'coordenador@caderneta.test',
    'coordenador',
    'Coord#2026',
    'COORDENADOR',
    (SELECT id FROM turno WHERE nome = 'Manhã')
);

COMMIT;

-- =====================================================
-- FIM DO SCRIPT DE DADOS FICTICIOS
-- =====================================================
