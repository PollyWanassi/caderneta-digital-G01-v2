package ao.isptec.caderneta.security;

import ao.isptec.caderneta.exception.AcessoNegadoException;
import ao.isptec.caderneta.model.Perfil;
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

    /**
     * Exige sessão válida (401 se não houver). Quem ainda tem de trocar a palavra-passe
     * temporária fica bloqueado (403) até a trocar.
     */
    public Optional<Sessao> exigir(HttpExchange troca) throws IOException {
        Optional<Sessao> sessao = exigirMesmoComTroca(troca);
        if (sessao.isPresent() && sessao.get().deveAlterarSenha()) {
            Http.erro(troca, 403,
                    "Tem de alterar a palavra-passe temporária antes de continuar.");
            return Optional.empty();
        }
        return sessao;
    }

    /** Só para /api/eu e /api/alterar-senha: deixa passar quem ainda tem de trocar a palavra-passe. */
    public Optional<Sessao> exigirMesmoComTroca(HttpExchange troca) throws IOException {
        Optional<Sessao> sessao = actual(troca);
        if (sessao.isEmpty()) {
            Http.erro(troca, 401, "Sessão inválida ou expirada. Inicie sessão.");
        }
        return sessao;
    }

    /**
     * Para filtrar turmas e alunos por turno.
     * Devolve o turno a que a sessão está limitada, ou vazio se não há limite (director).
     * Um coordenador sem turno não pode ver nada: lança acesso negado.
     */
    public static Optional<Long> turnoPermitido(Sessao sessao) {
        if (sessao.perfil() == Perfil.DIRECTOR) {
            return Optional.empty();
        }
        if (sessao.turnoId() == null) {
            throw new AcessoNegadoException(
                    "O seu utilizador ainda não tem turno. Peça ao Director para o associar.");
        }
        return Optional.of(sessao.turnoId());
    }
}