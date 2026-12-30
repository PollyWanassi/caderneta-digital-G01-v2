package ao.isptec.caderneta.security;

import ao.isptec.caderneta.model.Utilizador;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Mapa de sessões em memória. A sessão termina após 30 minutos sem actividade. */
public class GestorSessoes {

    private static final int TAMANHO_TOKEN = 32;   // bytes = 256 bits

    private final Duration inactividadeMaxima;
    private final Map<String, Sessao> sessoes = new ConcurrentHashMap<>();
    private final SecureRandom aleatorio = new SecureRandom();

    public GestorSessoes() {
        this(Duration.ofMinutes(30));
    }

    public GestorSessoes(Duration inactividadeMaxima) {
        if (inactividadeMaxima == null || inactividadeMaxima.isZero()
                || inactividadeMaxima.isNegative()) {
            throw new IllegalArgumentException("A duração da sessão tem de ser positiva.");
        }
        this.inactividadeMaxima = inactividadeMaxima;
    }

    public Sessao criar(Utilizador utilizador) {
        byte[] bytes = new byte[TAMANHO_TOKEN];
        aleatorio.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

                      Sessao sessao = new Sessao(token, utilizador.getId(), utilizador.getUsername(),
                utilizador.getPerfil(), utilizador.getTurnoId(), utilizador.isDeveAlterarSenha(),
                Instant.now().plus(inactividadeMaxima));
                sessoes.put(token, sessao);
                return sessao;
    }

    /** Devolve a sessão se for válida e renova-a: o relógio de inactividade recomeça. */
    public Optional<Sessao> obter(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        Sessao sessao = sessoes.get(token);
        if (sessao == null) {
            return Optional.empty();
        }
        if (sessao.expirou()) {
            sessoes.remove(token, sessao);
            return Optional.empty();
        }
        Sessao renovada = sessao.renovada(Instant.now().plus(inactividadeMaxima));
        sessoes.replace(token, sessao, renovada);
        return Optional.of(renovada);
    }

    public void terminar(String token) {
        if (token != null) {
            sessoes.remove(token);
        }
    }
}