package ao.isptec.caderneta.security;

import ao.isptec.caderneta.util.Http;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.Optional;

public class Autenticacao {

    public static final String COOKIE = "sessao";

    private final GestorSessoes sessoes;

    public Autenticacao(GestorSessoes sessoes) {
        this.sessoes = sessoes;
    }

    /** Devolve a sessão do pedido, se existir e for válida. */
    public Optional<Sessao> actual(HttpExchange troca) {
        return sessoes.obter(Http.lerCookie(troca, COOKIE));
    }

    /** Como actual(), mas responde 401 se não houver sessão válida. */
    public Optional<Sessao> exigir(HttpExchange troca) throws IOException {
        Optional<Sessao> sessao = actual(troca);
        if (sessao.isEmpty()) {
            Http.erro(troca, 401, "Sessão inválida ou expirada. Inicie sessão.");
        }
        return sessao;
    }
}
