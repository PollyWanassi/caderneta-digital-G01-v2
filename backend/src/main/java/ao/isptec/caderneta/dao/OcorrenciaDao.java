package ao.isptec.caderneta.dao;

import ao.isptec.caderneta.model.Ocorrencia;
import ao.isptec.caderneta.model.OcorrenciaDoAluno;

import java.util.List;

public interface OcorrenciaDao {

    /** Guarda a ocorrência e devolve-a com o id atribuído. */
    Ocorrencia guardar(Ocorrencia ocorrencia);

    /** Ocorrências em que o aluno está envolvido, da mais recente para a mais antiga. */
    List<OcorrenciaDoAluno> listarPorAluno(long alunoId);
}
