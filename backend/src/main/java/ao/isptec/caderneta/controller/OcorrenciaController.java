package ao.isptec.caderneta.controller;

import ao.isptec.caderneta.exception.AcessoNegadoException;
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
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class OcorrenciaController {

    private static final String BASE = "/api/ocorrencias";

    private final OcorrenciaService servico;
    private final Autenticacao autenticacao;

    public OcorrenciaController(OcorrenciaService servico, GestorSessoes sessoes) {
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

        // GET /api/ocorrencias/aluno/{id}: histórico do aluno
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

        if (!caminho.equals(BASE)) {
            Http.erro(troca, 404, "Endpoint não encontrado.");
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

        // Os campos "aluno_<id>" trazem o papel; vazio significa não envolvido
        Map<String, String> papeis = new LinkedHashMap<>();
        campos.forEach((nome, valor) -> {
            if (nome.startsWith("aluno_") && !valor.isBlank()) {
                papeis.put(nome.substring("aluno_".length()), valor);
            }
        });

        // Quem regista vem sempre da sessão, nunca do formulário
        Ocorrencia ocorrencia = servico.registar(
                campos.get("data"),
                campos.get("hora"),
                campos.get("local"),
                campos.get("tipo"),
                campos.get("gravidade"),
                campos.get("descricao"),
                sessao.get().utilizadorId(),
                sessao.get().turnoId(),
                papeis);

        Http.json(troca, 201, "{\"id\":" + ocorrencia.id()
                + ",\"mensagem\":" + Http.aspas("Ocorrência registada") + "}");
    }

    private static String json(OcorrenciaDoAluno o) {
        return "{\"id\":" + o.id()
                + ",\"dataHora\":" + Http.aspas(o.dataHora())
                + ",\"local\":" + Http.aspas(o.local())
                + ",\"tipo\":" + Http.aspas(o.tipo().name())
                + ",\"gravidade\":" + Http.aspas(o.gravidade().name())
                + ",\"descricao\":" + Http.aspas(o.descricao())
                + ",\"papel\":" + Http.aspas(o.papel().name()) + "}";
    }
}
