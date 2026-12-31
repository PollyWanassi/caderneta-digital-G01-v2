
package ao.isptec.caderneta.service;
import ao.isptec.caderneta.dao.AlunoDao;

import ao.isptec.caderneta.dao.TurmaDao;
import ao.isptec.caderneta.dao.TurnoDao;
import ao.isptec.caderneta.dao.CursoDao;
import ao.isptec.caderneta.dao.ClasseDao;
import ao.isptec.caderneta.exception.NaoEncontradoException;
import ao.isptec.caderneta.exception.ValidacaoException;
import ao.isptec.caderneta.model.Aluno;
import ao.isptec.caderneta.model.Turma;

import java.util.List;

public class TurmaService {

    private final TurmaDao turmas;
    private final TurnoDao turnos;
    private final CursoDao cursos;
    private final ClasseDao classes;
    private final AlunoDao alunos;

    public TurmaService(
            TurmaDao turmas,
            TurnoDao turnos,
            CursoDao cursos,
            ClasseDao classes,
            AlunoDao alunos) {

        this.turmas = turmas;
        this.turnos = turnos;
        this.cursos = cursos;
        this.classes = classes;
         this.alunos = alunos;
    }

    public List<Turma> listarPorTurno(long turnoId) {
        validarId(turnoId, "turno");
        validarTurno(turnoId);

        return turmas.listarPorTurno(turnoId);
    }

    public Turma buscarPorId(long id, long turnoId) {
        validarId(id, "turma");
        validarId(turnoId, "turno");

        Turma turma = turmas.buscarPorId(id)
                .orElseThrow(() ->
                        new NaoEncontradoException("Turma não encontrada."));

        if (turma.turnoId() != turnoId) {
            throw new NaoEncontradoException(
                    "Turma não encontrada neste turno."
            );
        }

        return turma;
    }

    public Turma guardar(
            String nome,
            String anoLectivo,
            long turnoId,
            long cursoId,
            long classeId) {

        validarNome(nome);
        validarAnoLectivo(anoLectivo);
        validarTurno(turnoId);
        validarCurso(cursoId);
        validarClasse(classeId);

        return turmas.guardar(
                nome.trim(),
                anoLectivo.trim(),
                turnoId,
                cursoId,
                classeId
        );
    }

    public Turma actualizar(
            long id,
            String nome,
            String anoLectivo,
            long turnoId,
            long cursoId,
            long classeId) {

        buscarPorId(id, turnoId);

        validarNome(nome);
        validarAnoLectivo(anoLectivo);
        validarTurno(turnoId);
        validarCurso(cursoId);
        validarClasse(classeId);

        return turmas.actualizar(
                id,
                nome.trim(),
                anoLectivo.trim(),
                turnoId,
                cursoId,
                classeId
        );
    }

    public void eliminar(long id, long turnoId) {
        buscarPorId(id, turnoId);
        turmas.eliminar(id);
    }

    private void validarNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new ValidacaoException(
                    "nome",
                    "O nome da turma é obrigatório."
            );
        }

        if (nome.trim().length() > 100) {
            throw new ValidacaoException(
                    "nome",
                    "O nome da turma não pode ultrapassar 100 caracteres."
            );
        }
    }

    private void validarAnoLectivo(String anoLectivo) {
        if (anoLectivo == null || anoLectivo.isBlank()) {
            throw new ValidacaoException(
                    "anoLectivo",
                    "O ano lectivo é obrigatório."
            );
        }

        if (anoLectivo.trim().length() > 20) {
            throw new ValidacaoException(
                    "anoLectivo",
                    "O ano lectivo não pode ultrapassar 20 caracteres."
            );
        }
    }

    private void validarTurno(long id) {
        validarId(id, "turno");

        if (turnos.buscarPorId(id).isEmpty()) {
            throw new NaoEncontradoException("Turno não encontrado.");
        }
    }

    private void validarCurso(long id) {
        validarId(id, "curso");

        if (cursos.buscarPorId(id).isEmpty()) {
            throw new NaoEncontradoException("Curso não encontrado.");
        }
    }

    private void validarClasse(long id) {
        validarId(id, "classe");

        if (classes.buscarPorId(id).isEmpty()) {
            throw new NaoEncontradoException("Classe não encontrada.");
        }
    }

    private void validarId(long id, String campo) {
        if (id <= 0) {
            throw new ValidacaoException(
                    campo,
                    "O identificador indicado é inválido."
            );
        }
    }

    public List<Aluno> listarAlunos(long turmaId, long turnoId) {

    buscarPorId(turmaId, turnoId);

    return alunos.listarPorTurma(turmaId);
    }

    public void associarAluno(
        long turmaId,
        long alunoId,
        long turnoId) {

    Turma turma = buscarPorId(turmaId, turnoId);

    Aluno aluno = alunos.buscarPorId(alunoId)
            .orElseThrow(() ->
                    new NaoEncontradoException(
                            "Aluno não encontrado."
                    ));

    if (!aluno.isActivo()) {
        throw new ValidacaoException(
                "aluno",
                "Não é possível associar um aluno desactivado."
        );
    }

    if (aluno.getTurmaId() != null) {

        if (aluno.getTurmaId().longValue() == turma.id()) {
            throw new ValidacaoException(
                    "aluno",
                    "O aluno já pertence a esta turma."
            );
        }

        throw new ValidacaoException(
                "aluno",
                "O aluno já pertence a outra turma."
        );
    }

    alunos.actualizarTurma(alunoId, turma.id());
}

    public void transferirAluno(
        long turmaId,
        long alunoId,
        long turnoId) {

    Turma turma = buscarPorId(turmaId, turnoId);

    Aluno aluno = alunos.buscarPorId(alunoId)
            .orElseThrow(() ->
                    new NaoEncontradoException(
                            "Aluno não encontrado."
                    ));

    if (!aluno.isActivo()) {
        throw new ValidacaoException(
                "aluno",
                "Não é possível transferir um aluno desactivado."
        );
    }

    if (aluno.getTurmaId() == null) {
        throw new ValidacaoException(
                "aluno",
                "O aluno não está associado a nenhuma turma."
        );
    }

    if (aluno.getTurmaId().longValue() == turma.id()) {
        throw new ValidacaoException(
                "aluno",
                "O aluno já pertence a esta turma."
        );
    }

    alunos.actualizarTurma(alunoId, turma.id());
}

public void removerAluno(
        long turmaId,
        long alunoId,
        long turnoId) {

    buscarPorId(turmaId, turnoId);

    Aluno aluno = alunos.buscarPorId(alunoId)
            .orElseThrow(() ->
                    new NaoEncontradoException(
                            "Aluno não encontrado."
                    ));

    if (aluno.getTurmaId() == null
            || aluno.getTurmaId().longValue() != turmaId) {

        throw new ValidacaoException(
                "aluno",
                "O aluno não pertence a esta turma."
        );
    }

    alunos.actualizarTurma(alunoId, null);
}
}
