
package ao.isptec.caderneta.dao;

import ao.isptec.caderneta.model.Turno;
import java.util.List;
import java.util.Optional;

public interface TurnoDao {

    List<Turno> listarTodos();

    Optional<Turno> buscarPorId(long id);

    Turno guardar(String nome);

    Turno actualizar(long id, String nome);

    void eliminar(long id);
}
