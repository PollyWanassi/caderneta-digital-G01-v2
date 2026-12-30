package ao.isptec.caderneta.model;

import java.time.LocalDateTime;

public record Ocorrencia(long id,
                         LocalDateTime dataHora,
                         String local,
                         TipoOcorrencia tipo,
                         Gravidade gravidade,
                         String descricao,
                         long registadaPor) {
}
