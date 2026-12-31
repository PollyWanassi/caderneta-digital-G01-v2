
package ao.isptec.caderneta.dao;

import ao.isptec.caderneta.model.Ocorrencia;
import ao.isptec.caderneta.model.OcorrenciaDoAluno;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface OcorrenciaDao {

    /** Guarda a ocorrência e devolve-a com o ID atribuído. */
    Ocorrencia guardar(Ocorrencia ocorrencia);

    /** Actualiza uma ocorrência pertencente ao turno indicado. */
    boolean actualizar(Ocorrencia ocorrencia, long turnoId);
    
    /** Lista ocorrências do turno, com filtros opcionais. */
    List<Ocorrencia> listar(
            long turnoId,
            Long alunoId,
            Long turmaId,
            LocalDate data
    );

    /** Consulta uma ocorrência, apenas se pertencer ao turno. */
    Optional<Ocorrencia> buscarPorId(long id, long turnoId);

    /** Histórico de um aluno, limitado ao turno. */
    List<OcorrenciaDoAluno> listarPorAluno(
            long alunoId,
            long turnoId
    );
}
