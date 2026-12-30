package ao.isptec.caderneta.dao;

import ao.isptec.caderneta.model.Medida;

import java.util.List;
import java.util.Optional;

public interface MedidaDao {

    Medida guardar(Medida medida);

    List<Medida> listarTodos();

    List<Medida> listarPorAluno(long alunoId);

    List<Medida> listarPorOcorrencia(long ocorrenciaId);

    Optional<Medida> buscarPorId(long id);

    Medida actualizar(long id, Medida medida);

    void remover(long id);
}