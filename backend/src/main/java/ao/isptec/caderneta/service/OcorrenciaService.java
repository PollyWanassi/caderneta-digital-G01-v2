package ao.isptec.caderneta.service;

import ao.isptec.caderneta.dao.OcorrenciaDao;
import ao.isptec.caderneta.exception.ValidacaoException;
import ao.isptec.caderneta.model.Gravidade;
import ao.isptec.caderneta.model.Ocorrencia;
import ao.isptec.caderneta.model.TipoOcorrencia;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

public class OcorrenciaService {

    private final OcorrenciaDao dao;

    public OcorrenciaService(OcorrenciaDao dao) {
        this.dao = dao;
    }

    /** Valida os dados e regista a ocorrência. */
    public Ocorrencia registar(String data, String hora, String local,
                               String tipo, String gravidade,
                               String descricao, long utilizadorId) {

        LocalDate dia;
        try {
            dia = LocalDate.parse(obrigatorio(data, "data", "Indique a data."));
        } catch (DateTimeParseException e) {
            throw new ValidacaoException("data", "Indique uma data válida.");
        }

        LocalTime momento;
        try {
            momento = LocalTime.parse(obrigatorio(hora, "hora", "Indique a hora."));
        } catch (DateTimeParseException e) {
            throw new ValidacaoException("hora", "Indique uma hora válida (HH:MM).");
        }

        LocalDateTime dataHora = LocalDateTime.of(dia, momento);

        if (dia.isAfter(LocalDate.now())) {
            throw new ValidacaoException("data", "A data não pode ser futura.");
        }
        if (dataHora.isAfter(LocalDateTime.now())) {
            throw new ValidacaoException("hora", "A hora não pode ser futura.");
        }

        String sitio = obrigatorio(local, "local", "Indique o local.");
        if (sitio.length() > 150) {
            throw new ValidacaoException("local",
                    "O local não pode ter mais de 150 caracteres.");
        }

        TipoOcorrencia tipoValido;
        try {
            tipoValido = TipoOcorrencia.valueOf(
                    obrigatorio(tipo, "tipo", "Seleccione o tipo."));
        } catch (IllegalArgumentException e) {
            throw new ValidacaoException("tipo", "Seleccione um tipo da lista.");
        }

        Gravidade gravidadeValida;
        try {
            gravidadeValida = Gravidade.valueOf(
                    obrigatorio(gravidade, "gravidade", "Seleccione a gravidade."));
        } catch (IllegalArgumentException e) {
            throw new ValidacaoException("gravidade",
                    "Seleccione uma gravidade da lista.");
        }

        String texto = obrigatorio(descricao, "descricao", "Escreva a descrição.")
                .replace("\r\n", "\n");
        if (texto.length() < 10 || texto.length() > 2000) {
            throw new ValidacaoException("descricao",
                    "A descrição deve ter entre 10 e 2000 caracteres.");
        }

        return dao.guardar(new Ocorrencia(0, dataHora, sitio, tipoValido,
                gravidadeValida, texto, utilizadorId));
    }

    private static String obrigatorio(String valor, String campo, String mensagem) {
        if (valor == null || valor.isBlank()) {
            throw new ValidacaoException(campo, mensagem);
        }
        return valor.strip();
    }
}
