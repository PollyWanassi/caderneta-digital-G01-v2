package ao.isptec.caderneta.controller;

import ao.isptec.caderneta.exception.AcessoNegadoException;
import ao.isptec.caderneta.model.Perfil;
import ao.isptec.caderneta.model.Utilizador;
import ao.isptec.caderneta.security.Autenticacao;
import ao.isptec.caderneta.security.GestorSessoes;
import ao.isptec.caderneta.security.Sessao;
import ao.isptec.caderneta.service.UtilizadorService;
import ao.isptec.caderneta.util.Http;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class UtilizadorController {

    private static final String BASE = "/api/utilizadores";

    private final UtilizadorService servico;
    private final Autenticacao autenticacao;

    public UtilizadorController(UtilizadorService servico, GestorSessoes sessoes) {
        this.servico = servico;
        this.autenticacao = new Autenticacao(sessoes);
    }

    public void registar(HttpServer servidor) {
        servidor.createContext(BASE, Http.seguro(this::gerir));
    }

    private void gerir(HttpExchange troca) throws IOException {

        Optional<Sessao> sessao = autenticacao.exigir(troca);
        if (sessao.isEmpty()) {
            return;   // já respondeu 401
        }

        // Apenas o Director gere utilizadores
        if (sessao.get().perfil() != Perfil.DIRECTOR) {
            throw new AcessoNegadoException("Apenas o Director pode gerir utilizadores.");
        }

        if (!troca.getRequestURI().getPath().equals(BASE)) {
            Http.erro(troca, 404, "Endpoint não encontrado.");
            return;
        }

        switch (troca.getRequestMethod()) {
            case "GET" -> listar(troca);
            case "POST" -> criar(troca);
            default -> {
                troca.getResponseHeaders().set("Allow", "GET, POST");
                Http.erro(troca, 405, "Método não permitido.");
            }
        }
    }

    private void listar(HttpExchange troca) throws IOException {
        List<Utilizador> utilizadores = servico.listarTodos();

        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < utilizadores.size(); i++) {
            if (i > 0) {
                json.append(",");
            }
            json.append(json(utilizadores.get(i)));
        }
        json.append("]");

        Http.json(troca, 200, json.toString());
    }

    private void criar(HttpExchange troca) throws IOException {
        Map<String, String> campos;
        try {
            campos = Http.lerFormulario(troca);
        } catch (IllegalArgumentException e) {
            Http.erro(troca, 400, "Formulário inválido.");
            return;
        }

        Utilizador novo = servico.registar(
                campos.get("nome"),
                campos.get("username"),
                campos.get("senha"),
                campos.get("perfil"),
                campos.get("turno_id"));

        Http.json(troca, 201, json(novo));
    }

    /** Nunca devolve o hash nem a palavra-passe. */
        /** Nunca devolve o hash nem a palavra-passe. */
    static String json(Utilizador u) {
        return "{\"id\":" + u.getId()
                + ",\"nome\":" + Http.aspas(u.getNome())
                + ",\"username\":" + Http.aspas(u.getUsername())
                + ",\"perfil\":" + Http.aspas(u.getPerfil().name())
                + ",\"turnoId\":" + (u.getTurnoId() == null ? "null" : u.getTurnoId())
                + ",\"turno\":" + (u.getTurnoNome() == null ? "null" : Http.aspas(u.getTurnoNome()))
                + ",\"activo\":" + u.isActivo()
                + ",\"deveAlterarSenha\":" + u.isDeveAlterarSenha()
                + "}";
    }
}