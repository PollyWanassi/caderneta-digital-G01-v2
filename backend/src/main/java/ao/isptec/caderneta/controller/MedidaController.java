package ao.isptec.caderneta.controller;

import ao.isptec.caderneta.exception.AcessoNegadoException;
import ao.isptec.caderneta.exception.ValidacaoException;
import ao.isptec.caderneta.model.Medida;
import ao.isptec.caderneta.model.Perfil;
import ao.isptec.caderneta.security.Autenticacao;
import ao.isptec.caderneta.security.GestorSessoes;
import ao.isptec.caderneta.security.Sessao;
import ao.isptec.caderneta.service.MedidaService;
import ao.isptec.caderneta.util.Http;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class MedidaController {

    private static final String BASE = "/api/medidas";

    private final MedidaService servico;
    private final Autenticacao autenticacao;

    public MedidaController(
            MedidaService servico,
            GestorSessoes sessoes) {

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
                    "Não tem autorização para gerir medidas."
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

        String parte = caminho.substring(
                (BASE + "/").length()
        );

        if (parte.endsWith("/cumprir")) {

            String textoId = parte.substring(
                    0,
                    parte.length() - "/cumprir".length()
            );

            long id = converterId(textoId);

            if (!metodo.equals("PUT")) {
                troca.getResponseHeaders().set(
                        "Allow",
                        "PUT"
                );
                Http.erro(
                        troca,
                        405,
                        "Método não permitido."
                );
                return;
            }

            marcarCumprida(troca, id);
            return;
        }

        long id = converterId(parte);

        switch (metodo) {

            case "GET" -> consultar(troca, id);

            case "PUT" -> actualizar(troca, id);

            case "DELETE" -> remover(troca, id);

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

    private void listar(HttpExchange troca)
            throws IOException {

        String query =
                troca.getRequestURI().getRawQuery();

        List<Medida> medidas;

        if (query == null || query.isBlank()) {

            medidas = servico.listarTodos();

        } else {

            Map<String, String> parametros =
                    lerParametros(query);

            String textoAluno =
                    parametros.get("alunoId");

            String textoOcorrencia =
                    parametros.get("ocorrenciaId");

            if (textoAluno != null
                    && !textoAluno.isBlank()) {

                long alunoId = converterId(textoAluno);

                medidas =
                        servico.listarPorAluno(alunoId);

            } else if (textoOcorrencia != null
                    && !textoOcorrencia.isBlank()) {

                long ocorrenciaId =
                        converterId(textoOcorrencia);

                medidas =
                        servico.listarPorOcorrencia(
                                ocorrenciaId
                        );

            } else {

                medidas = servico.listarTodos();
            }
        }

        StringBuilder json =
                new StringBuilder("[");

        for (int i = 0; i < medidas.size(); i++) {

            if (i > 0) {
                json.append(",");
            }

            json.append(json(medidas.get(i)));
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
            long id) throws IOException {

        Medida medida =
                servico.buscarPorId(id);

        Http.json(
                troca,
                200,
                json(medida)
        );
    }

    private void criar(
            HttpExchange troca) throws IOException {

        Map<String, String> campos =
                lerCampos(troca);

        if (campos == null) {
            return;
        }

        Medida medida =
                construirMedida(campos);

        Medida guardada =
                servico.guardar(medida);

        Http.json(
                troca,
                201,
                json(guardada)
        );
    }

    private void actualizar(
            HttpExchange troca,
            long id) throws IOException {

        Map<String, String> campos =
                lerCampos(troca);

        if (campos == null) {
            return;
        }

        Medida medida =
                construirMedida(campos);

        Medida actualizada =
                servico.actualizar(id, medida);

        Http.json(
                troca,
                200,
                json(actualizada)
        );
    }

    private void remover(
            HttpExchange troca,
            long id) throws IOException {

        servico.remover(id);

        Http.json(
                troca,
                200,
                "{\"mensagem\":\"Medida removida com sucesso.\"}"
        );
    }

    private void marcarCumprida(
            HttpExchange troca,
            long id) throws IOException {

        Medida medida =
                servico.marcarCumprida(id);

        Http.json(
                troca,
                200,
                json(medida)
        );
    }

    private Medida construirMedida(
            Map<String, String> campos) {

        long ocorrenciaId =
                converterId(campos.get("ocorrenciaId"));

        long alunoId =
                converterId(campos.get("alunoId"));

        String descricao =
                campos.get("descricao");

        String decisao =
                campos.get("decisao");

        LocalDate dataDecisao =
                converterData(
                        campos.get("dataDecisao"),
                        "dataDecisao"
                );

        LocalDate prazo =
                converterData(
                        campos.get("prazo"),
                        "prazo"
                );

        String estado =
                campos.get("estado");

        String textoDataCumprimento =
                campos.get("dataCumprimento");

        LocalDate dataCumprimento = null;

        if (textoDataCumprimento != null
                && !textoDataCumprimento.isBlank()) {

            dataCumprimento =
                    converterData(
                            textoDataCumprimento,
                            "dataCumprimento"
                    );
        }

        return new Medida(
                0,
                ocorrenciaId,
                alunoId,
                descricao,
                decisao,
                dataDecisao,
                prazo,
                estado,
                dataCumprimento
        );
    }

    private LocalDate converterData(
            String texto,
            String campo) {

        if (texto == null || texto.isBlank()) {

            throw new ValidacaoException(
                    campo,
                    "Introduza uma data válida."
            );
        }

        try {

            return LocalDate.parse(texto);

        } catch (DateTimeParseException e) {

            throw new ValidacaoException(
                    campo,
                    "Utilize o formato de data AAAA-MM-DD."
            );
        }
    }

    private long converterId(String texto) {

        if (texto == null || texto.isBlank()) {

            throw new ValidacaoException(
                    "id",
                    "O identificador é obrigatório."
            );
        }

        try {

            long id = Long.parseLong(texto);

            if (id <= 0) {
                throw new NumberFormatException();
            }

            return id;

        } catch (NumberFormatException e) {

            throw new ValidacaoException(
                    "id",
                    "O identificador é inválido."
            );
        }
    }

    private Map<String, String> lerCampos(
            HttpExchange troca) throws IOException {

        try {

            return Http.lerFormulario(troca);

        } catch (IllegalArgumentException e) {

            Http.erro(
                    troca,
                    400,
                    "Formulário inválido."
            );

            return null;
        }
    }

    private Map<String, String> lerParametros(
            String query) {

        Map<String, String> parametros =
                new java.util.HashMap<>();

        for (String par : query.split("&")) {

            String[] partes =
                    par.split("=", 2);

            String chave =
                    java.net.URLDecoder.decode(
                            partes[0],
                            java.nio.charset.StandardCharsets.UTF_8
                    );

            String valor =
                    partes.length > 1
                            ? java.net.URLDecoder.decode(
                                    partes[1],
                                    java.nio.charset.StandardCharsets.UTF_8
                            )
                            : "";

            parametros.put(chave, valor);
        }

        return parametros;
    }

    private static String json(Medida medida) {

        return "{"
                + "\"id\":" + medida.getId()
                + ",\"ocorrenciaId\":"
                + medida.getOcorrenciaId()
                + ",\"alunoId\":"
                + medida.getAlunoId()
                + ",\"descricao\":"
                + Http.aspas(medida.getDescricao())
                + ",\"decisao\":"
                + Http.aspas(medida.getDecisao())
                + ",\"dataDecisao\":"
                + Http.aspas(
                        medida.getDataDecisao().toString()
                )
                + ",\"prazo\":"
                + Http.aspas(
                        medida.getPrazo().toString()
                )
                + ",\"estado\":"
                + Http.aspas(medida.getEstado())
                + ",\"dataCumprimento\":"
                + Http.aspas(
                        medida.getDataCumprimento() == null
                                ? null
                                : medida.getDataCumprimento().toString()
                )
                + "}";
    }
}