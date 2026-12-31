
package ao.isptec.caderneta.controller;

import ao.isptec.caderneta.exception.AcessoNegadoException;
import ao.isptec.caderneta.exception.ValidacaoException;
import ao.isptec.caderneta.model.Ocorrencia;
import ao.isptec.caderneta.model.OcorrenciaDoAluno;
import ao.isptec.caderneta.model.Perfil;
import ao.isptec.caderneta.security.Autenticacao;
import ao.isptec.caderneta.security.GestorSessoes;
import ao.isptec.caderneta.security.Sessao;
import ao.isptec.caderneta.service.OcorrenciaService;
import ao.isptec.caderneta.util.Http;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class OcorrenciaController {

    private static final String BASE = "/api/ocorrencias";

    private final OcorrenciaService servico;
    private final Autenticacao autenticacao;

    public OcorrenciaController(
            OcorrenciaService servico,
            GestorSessoes sessoes) {

        this.servico = servico;
        this.autenticacao = new Autenticacao(sessoes);
    }

    public void registar(HttpServer servidor) {
        servidor.createContext(BASE, Http.seguro(this::gerir));
    }

    private void gerir(HttpExchange troca) throws IOException {

        Optional<Sessao> sessao = autenticacao.exigir(troca);

        if (sessao.isEmpty()) {
            return;
        }

        if (sessao.get().perfil() != Perfil.COORDENADOR) {
            throw new AcessoNegadoException(
                    "Apenas o Coordenador pode aceder às ocorrências.");
        }

        String caminho = troca.getRequestURI().getPath();
        String metodo = troca.getRequestMethod();

        // GET /api/ocorrencias/aluno/{id}
        if (caminho.matches(BASE + "/aluno/\\d{1,18}")) {

            if (Http.metodoPermitido(troca, "GET")) {

                long alunoId = Long.parseLong(
                        caminho.substring(caminho.lastIndexOf('/') + 1));

                Http.json(troca, 200, servico
                        .historico(alunoId, sessao.get().turnoId())
                        .stream()
                        .map(OcorrenciaController::json)
                        .collect(Collectors.joining(",", "[", "]")));
            }

            return;
        }

        // GET /api/ocorrencias/{id}
        // PUT /api/ocorrencias/{id}
        if (caminho.matches(BASE + "/\\d{1,18}")) {

            long id = Long.parseLong(
                    caminho.substring(caminho.lastIndexOf('/') + 1));

            if ("GET".equals(metodo)) {

                if (!Http.metodoPermitido(troca, "GET")) {
                    return;
                }

                Ocorrencia ocorrencia = servico.consultar(
                        id, sessao.get().turnoId());

                Http.json(troca, 200, json(ocorrencia));
                return;
            }

            if ("PUT".equals(metodo)) {

                if (!Http.metodoPermitido(troca, "PUT")) {
                    return;
                }

                Map<String, String> campos;

                try {
                    campos = Http.lerFormulario(troca);
                } catch (IllegalArgumentException e) {
                    Http.erro(troca, 400, "Formulário inválido.");
                    return;
                }

                Map<String, String> papeis = extrairPapeis(campos);

                Ocorrencia ocorrencia = servico.actualizar(
                        id,
                        campos.get("data"),
                        campos.get("hora"),
                        campos.get("local"),
                        campos.get("tipo"),
                        campos.get("gravidade"),
                        campos.get("descricao"),
                        sessao.get().turnoId(),
                        papeis
                );

                Http.json(troca, 200,
                        "{\"id\":" + ocorrencia.id()
                        + ",\"mensagem\":"
                        + Http.aspas("Ocorrência actualizada") + "}");

                return;
            }

            Http.erro(troca, 405, "Método não permitido.");
            return;
        }

        // GET /api/ocorrencias
        // POST /api/ocorrencias
        if (!caminho.equals(BASE)) {
            Http.erro(troca, 404, "Endpoint não encontrado.");
            return;
        }

        if ("GET".equals(metodo)) {

            if (!Http.metodoPermitido(troca, "GET")) {
                return;
            }

            Map<String, String> filtros = parametros(
                    troca.getRequestURI().getRawQuery());

            Long alunoId = numeroOpcional(filtros.get("aluno"), "aluno");
            Long turmaId = numeroOpcional(filtros.get("turma"), "turma");
            String data = filtros.get("data");

            Http.json(troca, 200, servico.listar(
                    sessao.get().turnoId(),
                    alunoId,
                    turmaId,
                    data
            ).stream()
                    .map(OcorrenciaController::json)
                    .collect(Collectors.joining(",", "[", "]")));

            return;
        }

        if (!"POST".equals(metodo)) {
            Http.erro(troca, 405, "Método não permitido.");
            return;
        }

        if (!Http.metodoPermitido(troca, "POST")) {
            return;
        }

        Map<String, String> campos;

        try {
            campos = Http.lerFormulario(troca);
        } catch (IllegalArgumentException e) {
            Http.erro(troca, 400, "Formulário inválido.");
            return;
        }

        Map<String, String> papeis = extrairPapeis(campos);

        // O utilizador e o turno vêm sempre da sessão.
        Ocorrencia ocorrencia = servico.registar(
                campos.get("data"),
                campos.get("hora"),
                campos.get("local"),
                campos.get("tipo"),
                campos.get("gravidade"),
                campos.get("descricao"),
                sessao.get().utilizadorId(),
                sessao.get().turnoId(),
                papeis
        );

        Http.json(troca, 201,
                "{\"id\":" + ocorrencia.id()
                + ",\"mensagem\":"
                + Http.aspas("Ocorrência registada") + "}");
    }

    /** Extrai os alunos e respectivos papéis do formulário. */
    private static Map<String, String> extrairPapeis(
            Map<String, String> campos) {

        Map<String, String> papeis = new LinkedHashMap<>();

        campos.forEach((nome, valor) -> {
            if (nome.startsWith("aluno_") && !valor.isBlank()) {
                papeis.put(nome.substring("aluno_".length()), valor);
            }
        });

        return papeis;
    }

    private static Map<String, String> parametros(String query) {

        Map<String, String> resultado = new LinkedHashMap<>();

        if (query == null || query.isBlank()) {
            return resultado;
        }

        for (String parte : query.split("&")) {

            String[] campo = parte.split("=", 2);

            String nome = URLDecoder.decode(
                    campo[0], StandardCharsets.UTF_8);

            String valor = campo.length > 1
                    ? URLDecoder.decode(campo[1], StandardCharsets.UTF_8)
                    : "";

            resultado.put(nome, valor);
        }

        return resultado;
    }

    private static Long numeroOpcional(String valor, String campo) {

        if (valor == null || valor.isBlank()) {
            return null;
        }

        try {
            return Long.parseLong(valor);
        } catch (NumberFormatException e) {
            throw new ValidacaoException(
                    campo, "O identificador indicado é inválido.");
        }
    }

    private static String json(OcorrenciaDoAluno o) {

        return "{\"id\":" + o.id()
                + ",\"dataHora\":" + Http.aspas(o.dataHora())
                + ",\"local\":" + Http.aspas(o.local())
                + ",\"tipo\":" + Http.aspas(o.tipo().name())
                + ",\"gravidade\":" + Http.aspas(o.gravidade().name())
                + ",\"descricao\":" + Http.aspas(o.descricao())
                + ",\"papel\":" + Http.aspas(o.papel().name())
                + "}";
    }

    private static String json(Ocorrencia o) {

        String alunos = o.alunos().stream()
                .map(a -> "{\"alunoId\":" + a.alunoId()
                        + ",\"papel\":" + Http.aspas(a.papel().name())
                        + "}")
                .collect(Collectors.joining(",", "[", "]"));

        return "{\"id\":" + o.id()
                + ",\"dataHora\":" + Http.aspas(o.dataHora().toString())
                + ",\"local\":" + Http.aspas(o.local())
                + ",\"tipo\":" + Http.aspas(o.tipo().name())
                + ",\"gravidade\":" + Http.aspas(o.gravidade().name())
                + ",\"descricao\":" + Http.aspas(o.descricao())
                + ",\"alunos\":" + alunos
                + "}";
    }
}
