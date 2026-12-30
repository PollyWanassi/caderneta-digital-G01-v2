package ao.isptec.caderneta.dao;

import ao.isptec.caderneta.model.Ocorrencia;

public interface OcorrenciaDao {

    /** Guarda a ocorrência e devolve-a com o id atribuído. */
    Ocorrencia guardar(Ocorrencia ocorrencia);
}
