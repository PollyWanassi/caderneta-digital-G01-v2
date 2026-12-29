package ao.isptec.caderneta.controller;

import ao.isptec.caderneta.exception.AcessoNegadoException;
import ao.isptec.caderneta.model.Ocorrencia;
import ao.isptec.caderneta.model.Perfil;
import ao.isptec.caderneta.security.Autenticacao;
import ao.isptec.caderneta.security.GestorSessoes;
import ao.isptec.caderneta.security.Sessao;
import ao.isptec.caderneta.service.OcorrenciaService;
import ao.isptec.caderneta.util.Http;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;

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
                    "Apenas o Coordenador pode registar ocorrências.");
        }

        if (!troca.getRequestURI().getPath().equals(BASE)) {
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

        // Quem regista vem sempre da sessão, nunca do formulário
        Ocorrencia ocorrencia = servico.registar(
                campos.get("data"),
                campos.get("hora"),
                campos.get("local"),
                campos.get("tipo"),
                campos.get("gravidade"),
                campos.get("descricao"),
                sessao.get().utilizadorId());

        Http.json(troca, 201, "{\"id\":" + ocorrencia.id()
                + ",\"mensagem\":" + Http.aspas("Ocorrência registada") + "}");
    }
}
