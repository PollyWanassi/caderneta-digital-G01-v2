package ao.isptec.caderneta.controller;

import ao.isptec.caderneta.exception.AcessoNegadoException;
import ao.isptec.caderneta.exception.ValidacaoException;
import ao.isptec.caderneta.model.Curso;
import ao.isptec.caderneta.model.Perfil;
import ao.isptec.caderneta.security.Autenticacao;
import ao.isptec.caderneta.security.GestorSessoes;
import ao.isptec.caderneta.security.Sessao;
import ao.isptec.caderneta.service.CursoService;
import ao.isptec.caderneta.util.Http;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class CursoController {

    private static final String BASE = "/api/cursos";

    private final CursoService servico;
    private final Autenticacao autenticacao;

    public CursoController(CursoService servico, GestorSessoes sessoes) {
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

        if (sessao.get().perfil() != Perfil.DIRECTOR
                && sessao.get().perfil() != Perfil.COORDENADOR) {
            throw new AcessoNegadoException(
                    "Não tem permissão para consultar cursos."
            );
        }

        if (caminho.equals(BASE)) 
        {
            if (metodo.equals("GET")) {
                listar(troca);

            } else if (metodo.equals("POST")) {

                if (sessao.get().perfil() != Perfil.DIRECTOR) {
                    throw new AcessoNegadoException(
                            "Apenas o Director pode criar cursos."
                    );
                }

                criar(troca);

            } else {
                troca.getResponseHeaders().set("Allow", "GET, POST");
                Http.erro(troca, 405, "Método não permitido.");
            }

            return;
        }
        
        if (sessao.get().perfil() != Perfil.DIRECTOR) {
            throw new AcessoNegadoException(
                    "Apenas o Director pode alterar ou remover cursos."
            );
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
            throw new ValidacaoException(
                    "id",
                    "O identificador do curso é inválido."
            );
        }

        if (id <= 0) {
            throw new ValidacaoException(
                    "id",
                    "O identificador do curso é inválido."
            );
        }

        switch (metodo) {
            case "GET" -> consultar(troca, id);
            case "PUT" -> actualizar(troca, id);
            case "DELETE" -> eliminar(troca, id);

            default -> {
                troca.getResponseHeaders().set(
                        "Allow", "GET, PUT, DELETE"
                );
                Http.erro(troca, 405, "Método não permitido.");
            }
        }
    }

    private void listar(HttpExchange troca) throws IOException {

        List<Curso> cursos = servico.listarTodos();

        StringBuilder json = new StringBuilder("[");

        for (int i = 0; i < cursos.size(); i++) {
            if (i > 0) {
                json.append(",");
            }

            json.append(json(cursos.get(i)));
        }

        json.append("]");

        Http.json(troca, 200, json.toString());
    }

    private void consultar(HttpExchange troca, long id)
            throws IOException {

        Curso curso = servico.buscarPorId(id);

        Http.json(troca, 200, json(curso));
    }

    private void criar(HttpExchange troca) throws IOException {

        Map<String, String> campos = lerCampos(troca);

        if (campos == null) {
            return;
        }

        String nome = campos.get("nome");

        Curso curso = servico.guardar(nome);

        Http.json(troca, 201, json(curso));
    }

    private void actualizar(HttpExchange troca, long id)
            throws IOException {

        Map<String, String> campos = lerCampos(troca);

        if (campos == null) {
            return;
        }

        String nome = campos.get("nome");

        Curso curso = servico.actualizar(id, nome);

        Http.json(troca, 200, json(curso));
    }

    private void eliminar(HttpExchange troca, long id)
            throws IOException {

        servico.eliminar(id);

        Http.json(
                troca,
                200,
                "{\"mensagem\":\"Curso eliminado com sucesso.\"}"
        );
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

    private static String json(Curso curso) {

        return "{\"id\":" + curso.id()
                + ",\"nome\":" + Http.aspas(curso.nome())
                + "}";
    }
}