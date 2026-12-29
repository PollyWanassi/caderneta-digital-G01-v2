package ao.isptec.caderneta.dao;

import ao.isptec.caderneta.model.Classe;
import java.util.List;
import java.util.Optional;

public interface ClasseDao {

    List<Classe> listarTodos();

    Optional<Classe> buscarPorId(long id);

    Classe guardar(String nome);

    Classe actualizar(long id, String nome);

    void eliminar(long id);
}