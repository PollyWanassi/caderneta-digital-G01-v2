package ao.isptec.caderneta.dao;

import ao.isptec.caderneta.model.Curso;
import java.util.List;
import java.util.Optional;

public interface CursoDao {

    List<Curso> listarTodos();

    Optional<Curso> buscarPorId(long id);

    Curso guardar(String nome);

    Curso actualizar(long id, String nome);

    void eliminar(long id);
}