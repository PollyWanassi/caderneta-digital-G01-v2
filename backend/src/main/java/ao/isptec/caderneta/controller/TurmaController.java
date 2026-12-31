package ao.isptec.caderneta.controller;

import ao.isptec.caderneta.exception.AcessoNegadoException;
import ao.isptec.caderneta.exception.ValidacaoException;
import ao.isptec.caderneta.model.Aluno;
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

    public TurmaController(
            TurmaService servico,
            GestorSessoes sessoes) {

        this.servico = servico;
        this.autenticacao = new Autenticacao(sessoes);
    }

    public void registar(HttpServer servidor) {
        servidor.createContext(
                BASE,
                Http.seguro(this::gerir)
        );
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
                troca.getResponseHeaders().set(
                        "Allow",
                        "GET, POST"
                );

                Http.erro(
                        troca,
                        405,
                        "Método não permitido."
                );
            }

            return;
        }

        if (!caminho.startsWith(BASE + "/")) {
            Http.erro(
                    troca,
                    404,
                    "Endpoint não encontrado."
            );

            return;
        }

        String textoId = caminho.substring(
                (BASE + "/").length()
        );

        /*
         * GET  /api/turmas/{turmaId}/alunos
         * POST /api/turmas/{turmaId}/alunos
         */
        String prefixoAlunos = BASE + "/";
        String resto = caminho.substring(
                prefixoAlunos.length()
        );

        if (resto.matches("\\d+/alunos")) {

            long turmaId = Long.parseLong(
                    resto.substring(
                            0,
                            resto.indexOf("/")
                    )
            );

            switch (metodo) {

                case "GET" -> listarAlunos(
                        troca,
                        turmaId,
                        turnoId
                );

                case "POST" -> associarAluno(
                        troca,
                        turmaId,
                        turnoId
                );

                default -> {
                    troca.getResponseHeaders().set(
                            "Allow",
                            "GET, POST"
                    );

                    Http.erro(
                            troca,
                            405,
                            "Método não permitido."
                    );
                }
            }

            return;
        }

        /*
         * PUT    /api/turmas/{turmaId}/alunos/{alunoId}
         * DELETE /api/turmas/{turmaId}/alunos/{alunoId}
         */
        if (resto.matches("\\d+/alunos/\\d+")) {

            String[] partes = resto.split("/");

            long turmaId = Long.parseLong(partes[0]);
            long alunoId = Long.parseLong(partes[2]);

            switch (metodo) {

                case "PUT" -> transferirAluno(
                        troca,
                        turmaId,
                        alunoId,
                        turnoId
                );

                case "DELETE" -> removerAluno(
                        troca,
                        turmaId,
                        alunoId,
                        turnoId
                );

                default -> {
                    troca.getResponseHeaders().set(
                            "Allow",
                            "PUT, DELETE"
                    );

                    Http.erro(
                            troca,
                            405,
                            "Método não permitido."
                    );
                }
            }

            return;
        }

        /*
         * Operações normais da turma:
         * GET    /api/turmas/{id}
         * PUT    /api/turmas/{id}
         * DELETE /api/turmas/{id}
         */
        long id;

        try {
            id = Long.parseLong(textoId);

        } catch (NumberFormatException e) {
            throw new ValidacaoException(
                    "id",
                    "Identificador da turma inválido."
            );
        }

        if (id <= 0) {
            throw new ValidacaoException(
                    "id",
                    "Identificador da turma inválido."
            );
        }

        switch (metodo) {

            case "GET" -> consultar(
                    troca,
                    id,
                    turnoId
            );

            case "PUT" -> actualizar(
                    troca,
                    id,
                    turnoId
            );

            case "DELETE" -> eliminar(
                    troca,
                    id,
                    turnoId
            );

            default -> {
                troca.getResponseHeaders().set(
                        "Allow",
                        "GET, PUT, DELETE"
                );

                Http.erro(
                        troca,
                        405,
                        "Método não permitido."
                );
            }
        }
    }

    private void listar(
            HttpExchange troca,
            long turnoId) throws IOException {

        List<Turma> turmas = servico.listarPorTurno(
                turnoId
        );

        StringBuilder json = new StringBuilder("[");

        for (int i = 0; i < turmas.size(); i++) {

            if (i > 0) {
                json.append(",");
            }

            json.append(
                    json(turmas.get(i))
            );
        }

        json.append("]");

        Http.json(
                troca,
                200,
                json.toString()
        );
    }

    private void consultar(
            HttpExchange troca,
            long id,
            long turnoId) throws IOException {

        Turma turma = servico.buscarPorId(
                id,
                turnoId
        );

        Http.json(
                troca,
                200,
                json(turma)
        );
    }

    private void criar(
            HttpExchange troca,
            long turnoId) throws IOException {

        Map<String, String> campos = lerCampos(
                troca
        );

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

        Http.json(
                troca,
                201,
                json(turma)
        );
    }

    private void actualizar(
            HttpExchange troca,
            long id,
            long turnoId) throws IOException {

        Map<String, String> campos = lerCampos(
                troca
        );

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

        Http.json(
                troca,
                200,
                json(turma)
        );
    }

    private void eliminar(
            HttpExchange troca,
            long id,
            long turnoId) throws IOException {

        servico.eliminar(
                id,
                turnoId
        );

        Http.json(
                troca,
                200,
                "{\"mensagem\":\"Turma eliminada com sucesso.\"}"
        );
    }

    private void listarAlunos(
            HttpExchange troca,
            long turmaId,
            long turnoId) throws IOException {

        List<Aluno> alunos = servico.listarAlunos(
                turmaId,
                turnoId
        );

        StringBuilder json = new StringBuilder("[");

        for (int i = 0; i < alunos.size(); i++) {

            if (i > 0) {
                json.append(",");
            }

            Aluno aluno = alunos.get(i);

            json.append("{")
                    .append("\"id\":")
                    .append(aluno.getId())

                    .append(",\"numeroProcesso\":")
                    .append(
                            Http.aspas(
                                    aluno.getNumeroProcesso()
                            )
                    )

                    .append(",\"nome\":")
                    .append(
                            Http.aspas(
                                    aluno.getNome()
                            )
                    )

                    .append("}");
        }

        json.append("]");

        Http.json(
                troca,
                200,
                json.toString()
        );
    }

    private void associarAluno(
            HttpExchange troca,
            long turmaId,
            long turnoId) throws IOException {

        Map<String, String> campos = lerCampos(
                troca
        );

        if (campos == null) {
            return;
        }

        long alunoId = lerId(
                campos,
                "alunoId"
        );

        servico.associarAluno(
                turmaId,
                alunoId,
                turnoId
        );

        Http.json(
                troca,
                200,
                "{\"mensagem\":\"Aluno associado à turma com sucesso.\"}"
        );
    }

    private void transferirAluno(
            HttpExchange troca,
            long turmaId,
            long alunoId,
            long turnoId) throws IOException {

        servico.transferirAluno(
                turmaId,
                alunoId,
                turnoId
        );

        Http.json(
                troca,
                200,
                "{\"mensagem\":\"Aluno transferido para a turma com sucesso.\"}"
        );
    }

    private void removerAluno(
            HttpExchange troca,
            long turmaId,
            long alunoId,
            long turnoId) throws IOException {

        servico.removerAluno(
                turmaId,
                alunoId,
                turnoId
        );

        Http.json(
                troca,
                200,
                "{\"mensagem\":\"Aluno removido da turma com sucesso.\"}"
        );
    }

    private Map<String, String> lerCampos(
            HttpExchange troca) throws IOException {

        try {
            return Http.lerFormulario(
                    troca
            );

        } catch (IllegalArgumentException e) {

            Http.erro(
                    troca,
                    400,
                    "Formulário inválido."
            );

            return null;
        }
    }

    private long lerId(
            Map<String, String> campos,
            String campo) {

        try {
            return Long.parseLong(
                    campos
                            .getOrDefault(campo, "")
                            .trim()
            );

        } catch (NumberFormatException e) {

            throw new ValidacaoException(
                    campo,
                    "Identificador inválido."
            );
        }
    }

    private static String json(Turma turma) {

        return "{\"id\":" + turma.id()
                + ",\"nome\":"
                + Http.aspas(turma.nome())

                + ",\"anoLectivo\":"
                + Http.aspas(turma.anoLectivo())

                + ",\"turnoId\":"
                + turma.turnoId()

                + ",\"cursoId\":"
                + turma.cursoId()

                + ",\"classeId\":"
                + turma.classeId()

                + "}";
    }
}