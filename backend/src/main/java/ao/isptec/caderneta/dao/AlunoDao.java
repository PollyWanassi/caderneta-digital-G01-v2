package ao.isptec.caderneta.dao;

import ao.isptec.caderneta.model.Aluno;
import java.util.List;
import java.util.Optional;

public interface AlunoDao {

    Aluno guardar(Aluno aluno);

    List<Aluno> listarTodos();

    List<Aluno> listarPorTurno(long turnoId);

    Optional<Aluno> buscarPorId(long id);

    Optional<Aluno> buscarPorNumeroProcesso(String numeroProcesso);

    Aluno actualizar(long id, Aluno aluno);

    void desactivar(long id);

    List<Aluno> listarPorTurma(long turmaId);

    void actualizarTurma(long alunoId, Long turmaId);
}
