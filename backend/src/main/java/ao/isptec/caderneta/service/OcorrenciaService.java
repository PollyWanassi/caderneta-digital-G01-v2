package ao.isptec.caderneta.service;

import ao.isptec.caderneta.dao.AlunoDao;
import ao.isptec.caderneta.dao.OcorrenciaDao;
import ao.isptec.caderneta.exception.AcessoNegadoException;
import ao.isptec.caderneta.exception.ValidacaoException;
import ao.isptec.caderneta.model.Aluno;
import ao.isptec.caderneta.model.AlunoEnvolvido;
import ao.isptec.caderneta.model.Gravidade;
import ao.isptec.caderneta.model.PapelAluno;
import ao.isptec.caderneta.model.Ocorrencia;
import ao.isptec.caderneta.model.OcorrenciaDoAluno;
import ao.isptec.caderneta.model.TipoOcorrencia;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class OcorrenciaService {

    private final OcorrenciaDao dao;

    private final AlunoDao alunoDao;

    public OcorrenciaService(OcorrenciaDao dao, AlunoDao alunoDao) {
        this.dao = dao;
        this.alunoDao = alunoDao;
    }

    /** Valida os dados e regista a ocorrência. */
    public Ocorrencia registar(String data, String hora, String local,
                               String tipo, String gravidade,
                               String descricao, long utilizadorId,
                               Long turnoId, Map<String, String> papeis) {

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
                gravidadeValida, texto, utilizadorId,
                validarAlunos(papeis, turnoId)));
    }

    /** Histórico de um aluno activo do turno do coordenador. */
    public List<OcorrenciaDoAluno> historico(long alunoId, Long turnoId) {
        boolean doTurno = turnoId != null
                && alunoDao.listarPorTurno(turnoId).stream()
                        .anyMatch(aluno -> aluno.getId() == alunoId);
        if (!doTurno) {
            throw new AcessoNegadoException(
                    "Só pode consultar alunos activos do seu turno.");
        }
        return dao.listarPorAluno(alunoId);
    }

    /** Recebe "id do aluno" -> "papel" e só aceita alunos do turno do coordenador. */
    private List<AlunoEnvolvido> validarAlunos(Map<String, String> papeis, Long turnoId) {

        List<AlunoEnvolvido> envolvidos = new ArrayList<>();
        if (papeis.isEmpty()) {
            return envolvidos;
        }

        Set<String> doTurno = turnoId == null
                ? Set.of()
                : alunoDao.listarPorTurno(turnoId).stream()
                        .map(Aluno::getId)
                        .map(String::valueOf)
                        .collect(Collectors.toSet());

        for (Map.Entry<String, String> entrada : papeis.entrySet()) {
            if (!doTurno.contains(entrada.getKey())) {
                throw new ValidacaoException("alunos",
                        "Só pode associar alunos activos do seu turno.");
            }

            PapelAluno papel;
            try {
                papel = PapelAluno.valueOf(entrada.getValue());
            } catch (IllegalArgumentException e) {
                throw new ValidacaoException("alunos",
                        "O papel deve ser Autor, Vítima ou Outro.");
            }

            envolvidos.add(new AlunoEnvolvido(Long.parseLong(entrada.getKey()), papel));
        }
        return envolvidos;
    }

    private static String obrigatorio(String valor, String campo, String mensagem) {
        if (valor == null || valor.isBlank()) {
            throw new ValidacaoException(campo, mensagem);
        }
        return valor.strip();
    }
}
