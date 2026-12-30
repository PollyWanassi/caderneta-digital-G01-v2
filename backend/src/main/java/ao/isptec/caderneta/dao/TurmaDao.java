
package ao.isptec.caderneta.dao;

import ao.isptec.caderneta.model.Turma;
import java.util.List;
import java.util.Optional;

public interface TurmaDao {

    List<Turma> listarPorTurno(long turnoId);

    Optional<Turma> buscarPorId(long id);

    Turma guardar(
        String nome,
        String anoLectivo,
        long turnoId,
        long cursoId,
        long classeId
    );

    Turma actualizar(
        long id,
        String nome,
        String anoLectivo,
        long turnoId,
        long cursoId,
        long classeId
    );

    void eliminar(long id);
}
