
package ao.isptec.caderneta.service;

import ao.isptec.caderneta.dao.AlunoDao;
import ao.isptec.caderneta.dao.OcorrenciaDao;
import ao.isptec.caderneta.exception.AcessoNegadoException;
import ao.isptec.caderneta.exception.ValidacaoException;
import ao.isptec.caderneta.model.Aluno;
import ao.isptec.caderneta.model.AlunoEnvolvido;
import ao.isptec.caderneta.model.Gravidade;
import ao.isptec.caderneta.model.Ocorrencia;
import ao.isptec.caderneta.model.OcorrenciaDoAluno;
import ao.isptec.caderneta.model.PapelAluno;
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

    /** Regista uma ocorrência. */
    public Ocorrencia registar(
            String data,
            String hora,
            String local,
            String tipo,
            String gravidade,
            String descricao,
            long utilizadorId,
            Long turnoId,
            Map<String, String> papeis) {

        DadosValidados dados = validarDados(
                data, hora, local, tipo, gravidade, descricao, turnoId, papeis);

        return dao.guardar(new Ocorrencia(
                0,
                dados.dataHora(),
                dados.local(),
                dados.tipo(),
                dados.gravidade(),
                dados.descricao(),
                utilizadorId,
                dados.alunos()
        ));
    }

    /** Actualiza uma ocorrência existente do turno. */
    public Ocorrencia actualizar(
            long ocorrenciaId,
            String data,
            String hora,
            String local,
            String tipo,
            String gravidade,
            String descricao,
            Long turnoId,
            Map<String, String> papeis) {

        Ocorrencia original = consultar(ocorrenciaId, turnoId);

        DadosValidados dados = validarDados(
                data, hora, local, tipo, gravidade, descricao, turnoId, papeis);

        Ocorrencia actualizada = new Ocorrencia(
                original.id(),
                dados.dataHora(),
                dados.local(),
                dados.tipo(),
                dados.gravidade(),
                dados.descricao(),
                original.registadaPor(),
                dados.alunos()
        );

        if (!dao.actualizar(actualizada, turnoId)) {
            throw new ValidacaoException(
                    "ocorrencia",
                    "Não foi possível actualizar a ocorrência.");
        }

        return actualizada;
    }

    /** Lista ocorrências do turno com filtros opcionais. */
    public List<Ocorrencia> listar(
            Long turnoId,
            Long alunoId,
            Long turmaId,
            String data) {

        validarTurno(turnoId);

        if (alunoId != null) {
            validarId(alunoId, "aluno");
            validarAlunoDoTurno(alunoId, turnoId);
        }

        if (turmaId != null) {
            validarId(turmaId, "turma");
        }

        LocalDate dataFiltro = null;

        if (data != null && !data.isBlank()) {
            try {
                dataFiltro = LocalDate.parse(data);
            } catch (DateTimeParseException e) {
                throw new ValidacaoException(
                        "data", "Indique uma data válida.");
            }
        }

        return dao.listar(turnoId, alunoId, turmaId, dataFiltro);
    }

    /** Consulta uma ocorrência pertencente ao turno. */
    public Ocorrencia consultar(long ocorrenciaId, Long turnoId) {

        validarTurno(turnoId);
        validarId(ocorrenciaId, "ocorrencia");

        return dao.buscarPorId(ocorrenciaId, turnoId)
                .orElseThrow(() -> new ValidacaoException(
                        "ocorrencia",
                        "Ocorrência não encontrada no seu turno."));
    }

    /** Histórico de um aluno activo do turno do coordenador. */
    public List<OcorrenciaDoAluno> historico(
            long alunoId,
            Long turnoId) {

        validarTurno(turnoId);
        validarAlunoDoTurno(alunoId, turnoId);

        return dao.listarPorAluno(alunoId, turnoId);
    }

    /** Valida os dados comuns ao registo e à edição. */
    private DadosValidados validarDados(
            String data,
            String hora,
            String local,
            String tipo,
            String gravidade,
            String descricao,
            Long turnoId,
            Map<String, String> papeis) {

        LocalDate dia;

        try {
            dia = LocalDate.parse(
                    obrigatorio(data, "data", "Indique a data."));
        } catch (DateTimeParseException e) {
            throw new ValidacaoException("data", "Indique uma data válida.");
        }

        LocalTime momento;

        try {
            momento = LocalTime.parse(
                    obrigatorio(hora, "hora", "Indique a hora."));
        } catch (DateTimeParseException e) {
            throw new ValidacaoException(
                    "hora", "Indique uma hora válida (HH:MM).");
        }

        LocalDateTime dataHora = LocalDateTime.of(dia, momento);

        if (dia.isAfter(LocalDate.now())) {
            throw new ValidacaoException(
                    "data", "A data não pode ser futura.");
        }

        if (dataHora.isAfter(LocalDateTime.now())) {
            throw new ValidacaoException(
                    "hora", "A hora não pode ser futura.");
        }

        String sitio = obrigatorio(local, "local", "Indique o local.");

        if (sitio.length() > 150) {
            throw new ValidacaoException(
                    "local", "O local não pode ter mais de 150 caracteres.");
        }

        TipoOcorrencia tipoValido;

        try {
            tipoValido = TipoOcorrencia.valueOf(
                    obrigatorio(tipo, "tipo", "Seleccione o tipo."));
        } catch (IllegalArgumentException e) {
            throw new ValidacaoException(
                    "tipo", "Seleccione um tipo da lista.");
        }

        Gravidade gravidadeValida;

        try {
            gravidadeValida = Gravidade.valueOf(
                    obrigatorio(gravidade, "gravidade", "Seleccione a gravidade."));
        } catch (IllegalArgumentException e) {
            throw new ValidacaoException(
                    "gravidade", "Seleccione uma gravidade da lista.");
        }

        String texto = obrigatorio(
                descricao, "descricao", "Escreva a descrição.")
                .replace("\r\n", "\n");

        if (texto.length() < 10 || texto.length() > 2000) {
            throw new ValidacaoException(
                    "descricao",
                    "A descrição deve ter entre 10 e 2000 caracteres.");
        }

        return new DadosValidados(
                dataHora,
                sitio,
                tipoValido,
                gravidadeValida,
                texto,
                validarAlunos(papeis, turnoId)
        );
    }

    private void validarAlunoDoTurno(long alunoId, Long turnoId) {

        boolean doTurno = alunoDao.listarPorTurno(turnoId).stream()
                .anyMatch(aluno -> aluno.getId() == alunoId);

        if (!doTurno) {
            throw new AcessoNegadoException(
                    "Só pode consultar alunos activos do seu turno.");
        }
    }

    private void validarTurno(Long turnoId) {
        if (turnoId == null || turnoId <= 0) {
            throw new AcessoNegadoException(
                    "Não foi possível identificar o seu turno.");
        }
    }

    private void validarId(long id, String campo) {
        if (id <= 0) {
            throw new ValidacaoException(
                    campo, "O identificador indicado é inválido.");
        }
    }

    /** Valida os alunos associados à ocorrência. */
    private List<AlunoEnvolvido> validarAlunos(
            Map<String, String> papeis,
            Long turnoId) {

        List<AlunoEnvolvido> envolvidos = new ArrayList<>();

        if (papeis == null || papeis.isEmpty()) {
            return envolvidos;
        }

        validarTurno(turnoId);

        Set<String> doTurno = alunoDao.listarPorTurno(turnoId).stream()
                .map(Aluno::getId)
                .map(String::valueOf)
                .collect(Collectors.toSet());

        for (Map.Entry<String, String> entrada : papeis.entrySet()) {

            if (!doTurno.contains(entrada.getKey())) {
                throw new ValidacaoException(
                        "alunos",
                        "Só pode associar alunos activos do seu turno.");
            }

            PapelAluno papel;

            try {
                papel = PapelAluno.valueOf(entrada.getValue());
            } catch (IllegalArgumentException e) {
                throw new ValidacaoException(
                        "alunos",
                        "O papel indicado é inválido.");
            }

            try {
                long alunoId = Long.parseLong(entrada.getKey());
                envolvidos.add(new AlunoEnvolvido(alunoId, papel));
            } catch (NumberFormatException e) {
                throw new ValidacaoException(
                        "alunos",
                        "O identificador do aluno é inválido.");
            }
        }

        return envolvidos;
    }

    private static String obrigatorio(
            String valor,
            String campo,
            String mensagem) {

        if (valor == null || valor.isBlank()) {
            throw new ValidacaoException(campo, mensagem);
        }

        return valor.strip();
    }

    /** Estrutura com os dados já validados. */
    private record DadosValidados(
            LocalDateTime dataHora,
            String local,
            TipoOcorrencia tipo,
            Gravidade gravidade,
            String descricao,
            List<AlunoEnvolvido> alunos) {
    }
}
