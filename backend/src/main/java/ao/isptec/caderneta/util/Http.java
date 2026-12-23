package ao.isptec.caderneta.util;

import ao.isptec.caderneta.exception.ValidacaoException;
import ao.isptec.caderneta.exception.NaoEncontradoException;
import ao.isptec.caderneta.exception.AcessoNegadoException;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Funções de apoio para responder em HTTP
 * e centralizar o tratamento de erros.
 */
public final class Http {

    private static final Logger LOGGER =
            Logger.getLogger(Http.class.getName());

    private Http() {
    }

    /**
     * Intercepta as excepções e converte-as
     * nas respectivas respostas HTTP.
     */
    public static HttpHandler seguro(HttpHandler tratador) {

        return troca -> {

            try {

                tratador.handle(troca);

            } catch (ValidacaoException e) {

                LOGGER.warning(
                        "Erro de validação em "
                        + troca.getRequestURI().getPath()
                        + ": " + e.getMessage()
                );

                try {
                    erroValidacao(
                            troca,
                            400,
                            e.getMessage(),
                            e.getCampo()
                    );
                } catch (IOException ignorada) {
                    LOGGER.log(Level.WARNING,
                            "Não foi possível enviar a resposta.", ignorada);
                }

            } catch (NaoEncontradoException e) {

                LOGGER.warning(
                        "Recurso não encontrado em "
                        + troca.getRequestURI().getPath()
                        + ": " + e.getMessage()
                );

                responderErro(troca, 404, e.getMessage());

            } catch (AcessoNegadoException e) {

                LOGGER.warning(
                        "Acesso negado em "
                        + troca.getRequestURI().getPath()
                        + ": " + e.getMessage()
                );

                responderErro(troca, 403, e.getMessage());

            } catch (ErroHttp e) {

                responderErro(
                        troca,
                        e.getCodigo(),
                        e.getMessage()
                );

            } catch (Exception e) {

                LOGGER.log(
                        Level.SEVERE,
                        "Erro interno em "
                        + troca.getRequestURI().getPath(),
                        e
                );

                responderErro(
                        troca,
                        500,
                        "Ocorreu um erro interno. Tente novamente."
                );

            } finally {
                troca.close();
            }
        };
    }

    /**
     * Envia uma resposta de erro sem expor
     * detalhes internos da aplicação.
     */
    private static void responderErro(
            HttpExchange troca,
            int codigo,
            String mensagem) {

        try {
            erro(troca, codigo, mensagem);
        } catch (IOException e) {
            LOGGER.log(Level.WARNING,
                    "Falha ao enviar resposta HTTP.", e);
        }
    }

    /**
     * Resposta específica para erros de validação.
     * Inclui o nome do campo quando disponível.
     */
    private static void erroValidacao(
            HttpExchange troca,
            int codigo,
            String mensagem,
            String campo) throws IOException {

        String corpo = "{\"erro\":" + aspas(mensagem);

        if (campo != null && !campo.isBlank()) {
            corpo += ",\"campo\":" + aspas(campo);
        }

        corpo += "}";

        json(troca, codigo, corpo);
    }

    /** Devolve true se o método HTTP for o esperado. */
    public static boolean metodoPermitido(
            HttpExchange troca,
            String metodo) throws IOException {

        if (metodo.equals(troca.getRequestMethod())) {
            return true;
        }

        troca.getResponseHeaders().set("Allow", metodo);

        erro(troca, 405, "Método não permitido.");

        return false;
    }

    public static void enviarBytes(
            HttpExchange troca,
            int codigo,
            String tipo,
            byte[] bytes) throws IOException {

        troca.getResponseHeaders().set("Content-Type", tipo);
        troca.getResponseHeaders().set("Cache-Control", "no-store");

        troca.sendResponseHeaders(codigo, bytes.length);

        try (OutputStream saida = troca.getResponseBody()) {
            saida.write(bytes);
        }
    }

    public static void enviar(
            HttpExchange troca,
            int codigo,
            String tipo,
            String corpo) throws IOException {

        enviarBytes(
                troca,
                codigo,
                tipo,
                corpo.getBytes(StandardCharsets.UTF_8)
        );
    }

    public static void json(
            HttpExchange troca,
            int codigo,
            String json) throws IOException {

        enviar(
                troca,
                codigo,
                "application/json; charset=UTF-8",
                json
        );
    }

    public static void erro(
            HttpExchange troca,
            int codigo,
            String mensagem) throws IOException {

        json(
                troca,
                codigo,
                "{\"erro\":" + aspas(mensagem) + "}"
        );
    }

    /** Escapa caracteres especiais para utilização em JSON. */
    public static String aspas(String texto) {

        StringBuilder sb = new StringBuilder("\"");

        for (char c : texto.toCharArray()) {

            switch (c) {

                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");

                default -> {
                    if (c < 0x20) {
                        sb.append(
                                String.format("\\u%04x", (int) c)
                        );
                    } else {
                        sb.append(c);
                    }
                }
            }
        }

        return sb.append('"').toString();
    }
}
