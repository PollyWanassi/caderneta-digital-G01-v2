package ao.isptec.caderneta.model;

import java.time.LocalDateTime;
import java.util.List;

public record Ocorrencia(long id,
                         LocalDateTime dataHora,
                         String local,
                         TipoOcorrencia tipo,
                         Gravidade gravidade,
                         String descricao,
                         long registadaPor,
                         List<AlunoEnvolvido> alunos) {
}
