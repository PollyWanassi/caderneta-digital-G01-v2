
package ao.isptec.caderneta.controller;

import ao.isptec.caderneta.exception.AcessoNegadoException;
import ao.isptec.caderneta.exception.ValidacaoException;
import ao.isptec.caderneta.model.Perfil;
import ao.isptec.caderneta.model.Turma;
import ao.isptec.caderneta.security.Autenticacao;
import ao.isptec.caderneta.security.GestorSessoes;
import ao.isptec.caderneta.security.Sessao;
import ao.isptec.caderneta.service.TurmaService;
import ao.isptec.caderneta.util.Http;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class TurmaController {

    private static final String BASE = "/api/turmas";

    private final TurmaService servico;
    private final Autenticacao autenticacao;

    public TurmaController(TurmaService servico, GestorSessoes sessoes) {
        this.servico = servico;
        this.autenticacao = new Autenticacao(sessoes);
    }

    public void registar(HttpServer servidor) {
        servidor.createContext(BASE, Http.seguro(this::gerir));
    }

    private void gerir(HttpExchange troca) throws IOException {

        String caminho = troca.getRequestURI().getPath();
        String metodo = troca.getRequestMethod();

        Optional<Sessao> sessao = autenticacao.exigir(troca);

        if (sessao.isEmpty()) {
            return;
        }

        if (sessao.get().perfil() != Perfil.COORDENADOR) {
            throw new AcessoNegadoException(
                    "Apenas o Coordenador pode gerir as turmas do seu turno."
            );
        }

        Long turnoId = sessao.get().turnoId();

        if (turnoId == null || turnoId <= 0) {
            throw new ValidacaoException(
                    "turno",
                    "Não existe um turno associado a este coordenador."
            );
        }

        if (caminho.equals(BASE)) {
            if (metodo.equals("GET")) {
                listar(troca, turnoId);
            } else if (metodo.equals("POST")) {
                criar(troca, turnoId);
            } else {
                troca.getResponseHeaders().set("Allow", "GET, POST");
                Http.erro(troca, 405, "Método não permitido.");
            }
            return;
        }

        if (!caminho.startsWith(BASE + "/")) {
            Http.erro(troca, 404, "Endpoint não encontrado.");
            return;
        }

        String textoId = caminho.substring((BASE + "/").length());

        long id;
        try {
            id = Long.parseLong(textoId);
        } catch (NumberFormatException e) {
            throw new ValidacaoException("id", "Identificador da turma inválido.");
        }

        if (id <= 0) {
            throw new ValidacaoException("id", "Identificador da turma inválido.");
        }

        switch (metodo) {
            case "GET" -> consultar(troca, id, turnoId);
            case "PUT" -> actualizar(troca, id, turnoId);
            case "DELETE" -> eliminar(troca, id, turnoId);
            default -> {
                troca.getResponseHeaders().set("Allow", "GET, PUT, DELETE");
                Http.erro(troca, 405, "Método não permitido.");
            }
        }
    }

    private void listar(HttpExchange troca, long turnoId) throws IOException {
        List<Turma> turmas = servico.listarPorTurno(turnoId);

        StringBuilder json = new StringBuilder("[");

        for (int i = 0; i < turmas.size(); i++) {
            if (i > 0) {
                json.append(",");
            }
            json.append(json(turmas.get(i)));
        }

        json.append("]");
        Http.json(troca, 200, json.toString());
    }

    private void consultar(HttpExchange troca, long id, long turnoId)
            throws IOException {
        Turma turma = servico.buscarPorId(id, turnoId);
        Http.json(troca, 200, json(turma));
    }

    private void criar(HttpExchange troca, long turnoId) throws IOException {
        Map<String, String> campos = lerCampos(troca);
        if (campos == null) {
            return;
        }

        Turma turma = servico.guardar(
                campos.get("nome"),
                campos.get("anoLectivo"),
                turnoId,
                lerId(campos, "cursoId"),
                lerId(campos, "classeId")
        );

        Http.json(troca, 201, json(turma));
    }

    private void actualizar(HttpExchange troca, long id, long turnoId)
            throws IOException {
        Map<String, String> campos = lerCampos(troca);
        if (campos == null) {
            return;
        }

        Turma turma = servico.actualizar(
                id,
                campos.get("nome"),
                campos.get("anoLectivo"),
                turnoId,
                lerId(campos, "cursoId"),
                lerId(campos, "classeId")
        );

        Http.json(troca, 200, json(turma));
    }

    private void eliminar(HttpExchange troca, long id, long turnoId)
            throws IOException {
        servico.eliminar(id, turnoId);

        Http.json(troca, 200,
                "{\"mensagem\":\"Turma eliminada com sucesso.\"}");
    }

    private Map<String, String> lerCampos(HttpExchange troca)
            throws IOException {
        try {
            return Http.lerFormulario(troca);
        } catch (IllegalArgumentException e) {
            Http.erro(troca, 400, "Formulário inválido.");
            return null;
        }
    }

    private long lerId(Map<String, String> campos, String campo) {
        try {
            return Long.parseLong(campos.getOrDefault(campo, "").trim());
        } catch (NumberFormatException e) {
            throw new ValidacaoException(campo, "Identificador inválido.");
        }
    }

    private static String json(Turma turma) {
        return "{\"id\":" + turma.id()
                + ",\"nome\":" + Http.aspas(turma.nome())
                + ",\"anoLectivo\":" + Http.aspas(turma.anoLectivo())
                + ",\"turnoId\":" + turma.turnoId()
                + ",\"cursoId\":" + turma.cursoId()
                + ",\"classeId\":" + turma.classeId()
                + "}";
    }
}
