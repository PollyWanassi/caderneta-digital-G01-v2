package ao.isptec.caderneta.controller;

import ao.isptec.caderneta.exception.AcessoNegadoException;
import ao.isptec.caderneta.exception.ValidacaoException;
import ao.isptec.caderneta.model.Aluno;
import ao.isptec.caderneta.model.Perfil;
import ao.isptec.caderneta.security.Autenticacao;
import ao.isptec.caderneta.security.GestorSessoes;
import ao.isptec.caderneta.security.Sessao;
import ao.isptec.caderneta.service.AlunoService;
import ao.isptec.caderneta.util.Http;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class AlunoController {

    private static final String BASE = "/api/alunos";

    private final AlunoService servico;
    private final Autenticacao autenticacao;

    public AlunoController(
            AlunoService servico, GestorSessoes sessoes) {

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

        Perfil perfil = sessao.get().perfil();

        if (perfil != Perfil.DIRECTOR
                && perfil != Perfil.COORDENADOR) {

            throw new AcessoNegadoException(
                    "Não tem autorização para gerir alunos."
            );
        }

        if (caminho.equals(BASE)) {

            if (metodo.equals("GET")) {
                listar(troca);
            } else if (metodo.equals("POST")) {
                criar(troca);
            } else {
                troca.getResponseHeaders().set(
                        "Allow", "GET, POST"
                );
                Http.erro(troca, 405, "Método não permitido.");
            }

            return;
        }

        if (!caminho.startsWith(BASE + "/")) {
            Http.erro(troca, 404, "Endpoint não encontrado.");
            return;
        }

        String textoId = caminho.substring(
                (BASE + "/").length()
        );

        long id;

        try {
            id = Long.parseLong(textoId);
        } catch (NumberFormatException e) {
            throw new ValidacaoException(
                    "id",
                    "O identificador do aluno é inválido."
            );
        }

        if (id <= 0) {
            throw new ValidacaoException(
                    "id",
                    "O identificador do aluno é inválido."
            );
        }

        switch (metodo) {
            case "GET" -> consultar(troca, id);
            case "PUT" -> actualizar(troca, id);
            case "DELETE" -> desactivar(troca, id);

            default -> {
                troca.getResponseHeaders().set(
                        "Allow", "GET, PUT, DELETE"
                );
                Http.erro(troca, 405, "Método não permitido.");
            }
        }
    }

    private void listar(HttpExchange troca) throws IOException {

        String query = troca.getRequestURI().getRawQuery();

        List<Aluno> alunos;

        if (query == null || query.isBlank()) {
            alunos = servico.listarTodos();
        } else {
            Map<String, String> parametros = lerParametros(query);

            String textoTurno = parametros.get("turnoId");

            if (textoTurno == null || textoTurno.isBlank()) {
                throw new ValidacaoException(
                        "turnoId",
                        "O parâmetro turnoId é obrigatório."
                );
            }

            long turnoId;

            try {
                turnoId = Long.parseLong(textoTurno);
            } catch (NumberFormatException e) {
                throw new ValidacaoException(
                        "turnoId",
                        "O identificador do turno é inválido."
                );
            }

            alunos = servico.listarPorTurno(turnoId);
        }

        StringBuilder json = new StringBuilder("[");

        for (int i = 0; i < alunos.size(); i++) {
            if (i > 0) {
                json.append(",");
            }

            json.append(json(alunos.get(i)));
        }

        json.append("]");

        Http.json(troca, 200, json.toString());
    }

    private void consultar(HttpExchange troca, long id)
            throws IOException {

        Aluno aluno = servico.buscarPorId(id);

        Http.json(troca, 200, json(aluno));
    }

    private void criar(HttpExchange troca) throws IOException {

        Map<String, String> campos = lerCampos(troca);

        if (campos == null) {
            return;
        }

        Aluno aluno = construirAluno(campos);

        Aluno guardado = servico.guardar(aluno);

        Http.json(troca, 201, json(guardado));
    }

    private void actualizar(HttpExchange troca, long id)
            throws IOException {

        Map<String, String> campos = lerCampos(troca);

        if (campos == null) {
            return;
        }

        Aluno aluno = construirAluno(campos);

        Aluno actualizado = servico.actualizar(id, aluno);

        Http.json(troca, 200, json(actualizado));
    }

    private void desactivar(HttpExchange troca, long id)
            throws IOException {

        servico.desactivar(id);

        Http.json(
                troca,
                200,
                "{\"mensagem\":\"Aluno desactivado com sucesso.\"}"
        );
    }

    private Aluno construirAluno(Map<String, String> campos) {

        String nome = campos.get("nome");
        String numeroProcesso = campos.get("numeroProcesso");
        String textoData = campos.get("dataNascimento");
        String sexo = campos.get("sexo");
        String contacto = campos.get("contacto");
        String textoTurma = campos.get("turmaId");

        if (textoData == null || textoData.isBlank()) {
            throw new ValidacaoException(
                    "dataNascimento",
                    "Introduza a data de nascimento."
            );
        }

        LocalDate dataNascimento;

        try {
            dataNascimento = LocalDate.parse(textoData);
        } catch (DateTimeParseException e) {
            throw new ValidacaoException(
                    "dataNascimento",
                    "Utilize o formato de data AAAA-MM-DD."
            );
        }

        long turmaId;

        try {
            turmaId = Long.parseLong(textoTurma);
        } catch (NumberFormatException e) {
            throw new ValidacaoException(
                    "turmaId",
                    "Seleccione uma turma válida."
            );
        }

        return new Aluno(
                0,
                numeroProcesso,
                nome,
                dataNascimento,
                sexo,
                contacto,
                turmaId,
                true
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

    private Map<String, String> lerParametros(String query) {

        Map<String, String> parametros = new java.util.HashMap<>();

        for (String par : query.split("&")) {

            String[] partes = par.split("=", 2);

            String chave = URLDecoder.decode(
                    partes[0],
                    StandardCharsets.UTF_8
            );

            String valor = partes.length > 1
                    ? URLDecoder.decode(
                            partes[1],
                            StandardCharsets.UTF_8
                    )
                    : "";

            parametros.put(chave, valor);
        }

        return parametros;
    }

    private static String json(Aluno aluno) {

        return "{"
                + "\"id\":" + aluno.getId()
                + ",\"numeroProcesso\":"
                + Http.aspas(aluno.getNumeroProcesso())
                + ",\"nome\":" + Http.aspas(aluno.getNome())
                + ",\"dataNascimento\":"
                + Http.aspas(aluno.getDataNascimento().toString())
                + ",\"sexo\":" + Http.aspas(aluno.getSexo())
                + ",\"contacto\":" + Http.aspas(aluno.getContacto())
                + ",\"turmaId\":" + aluno.getTurmaId()
                + ",\"activo\":" + aluno.isActivo()
                + "}";
    }
}
