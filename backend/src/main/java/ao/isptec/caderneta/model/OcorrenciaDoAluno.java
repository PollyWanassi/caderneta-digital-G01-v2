package ao.isptec.caderneta.model;

/** Uma linha do histórico: a ocorrência e o papel que o aluno teve. */
public record OcorrenciaDoAluno(long id,
                                String dataHora,
                                String local,
                                TipoOcorrencia tipo,
                                Gravidade gravidade,
                                String descricao,
                                PapelAluno papel) {
}
