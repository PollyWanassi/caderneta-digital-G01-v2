package ao.isptec.caderneta.controller;

import ao.isptec.caderneta.exception.AcessoNegadoException;
import ao.isptec.caderneta.exception.ValidacaoException;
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

/** Gestão de coordenadores: só o director. */
public class CoordenadorController {

    private static final String BASE = "/api/coordenadores";

    private final UtilizadorService servico;
    private final Autenticacao autenticacao;

    public CoordenadorController(UtilizadorService servico, GestorSessoes sessoes) {
        this.servico = servico;
        this.autenticacao = new Autenticacao(sessoes);
    }

    public void registar(HttpServer servidor) {
        servidor.createContext(BASE, Http.seguro(this::gerir));
    }

    private void gerir(HttpExchange troca) throws IOException {

        Optional<Sessao> sessao = autenticacao.exigir(troca);
        if (sessao.isEmpty()) {
            return;   // já respondeu 401 ou 403
        }

        if (sessao.get().perfil() != Perfil.DIRECTOR) {
            throw new AcessoNegadoException("Apenas o Director pode gerir coordenadores.");
        }

        String caminho = troca.getRequestURI().getPath();
        String metodo = troca.getRequestMethod();

        if (caminho.equals(BASE)) {
            switch (metodo) {
                case "GET" -> listar(troca);
                case "POST" -> criar(troca);
                default -> {
                    troca.getResponseHeaders().set("Allow", "GET, POST");
                    Http.erro(troca, 405, "Método não permitido.");
                }
            }
            return;
        }

        // /api/coordenadores/{id}/turno
        if (caminho.startsWith(BASE + "/")) {
            String[] partes = caminho.substring(BASE.length() + 1).split("/");
            if (partes.length == 2 && partes[1].equals("turno")) {
                if (!metodo.equals("PUT")) {
                    troca.getResponseHeaders().set("Allow", "PUT");
                    Http.erro(troca, 405, "Método não permitido.");
                    return;
                }
                atribuirTurno(troca, lerId(partes[0]));
                return;
            }
        }

        Http.erro(troca, 404, "Endpoint não encontrado.");
    }

    private void listar(HttpExchange troca) throws IOException {
        List<Utilizador> coordenadores = servico.listarCoordenadores();

        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < coordenadores.size(); i++) {
            if (i > 0) {
                json.append(",");
            }
            json.append(UtilizadorController.json(coordenadores.get(i)));
        }
        json.append("]");

        Http.json(troca, 200, json.toString());
    }

    private void criar(HttpExchange troca) throws IOException {
        Map<String, String> campos = lerCampos(troca);
        if (campos == null) {
            return;
        }

        Utilizador novo = servico.registarCoordenador(
                campos.get("nome"),
                campos.get("username"),
                campos.get("senha"),
                campos.get("turno_id"));

        Http.json(troca, 201, UtilizadorController.json(novo));
    }

    private void atribuirTurno(HttpExchange troca, long coordenadorId) throws IOException {
        Map<String, String> campos = lerCampos(troca);
        if (campos == null) {
            return;
        }

        // O campo tem de vir no pedido (vazio = retirar o turno), para um pedido
        // incompleto não deixar o coordenador sem turno por engano
        if (!campos.containsKey("turno_id")) {
            throw new ValidacaoException("turno_id",
                    "Escolha um turno, ou «Sem turno» para o retirar.");
        }

        Utilizador coordenador = servico.atribuirTurno(coordenadorId, campos.get("turno_id"));

        Http.json(troca, 200, UtilizadorController.json(coordenador));
    }

    private static long lerId(String texto) {
        try {
            long id = Long.parseLong(texto);
            if (id > 0) {
                return id;
            }
        } catch (NumberFormatException e) {
            // cai para o erro abaixo
        }
        throw new ValidacaoException("id", "O identificador do coordenador é inválido.");
    }

    private Map<String, String> lerCampos(HttpExchange troca) throws IOException {
        try {
            return Http.lerFormulario(troca);
        } catch (IllegalArgumentException e) {
            Http.erro(troca, 400, "Formulário inválido.");
            return null;
        }
    }
}