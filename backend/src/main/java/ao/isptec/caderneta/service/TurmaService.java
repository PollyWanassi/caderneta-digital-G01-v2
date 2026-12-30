
package ao.isptec.caderneta.service;

import ao.isptec.caderneta.dao.TurmaDao;
import ao.isptec.caderneta.dao.TurnoDao;
import ao.isptec.caderneta.dao.CursoDao;
import ao.isptec.caderneta.dao.ClasseDao;
import ao.isptec.caderneta.exception.NaoEncontradoException;
import ao.isptec.caderneta.exception.ValidacaoException;
import ao.isptec.caderneta.model.Turma;

import java.util.List;

public class TurmaService {

    private final TurmaDao turmas;
    private final TurnoDao turnos;
    private final CursoDao cursos;
    private final ClasseDao classes;

    public TurmaService(
            TurmaDao turmas,
            TurnoDao turnos,
            CursoDao cursos,
            ClasseDao classes) {

        this.turmas = turmas;
        this.turnos = turnos;
        this.cursos = cursos;
        this.classes = classes;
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
}
