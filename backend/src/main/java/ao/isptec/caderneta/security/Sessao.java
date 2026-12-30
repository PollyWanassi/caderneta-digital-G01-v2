package ao.isptec.caderneta.security;

import ao.isptec.caderneta.model.Perfil;

import java.time.Instant;

/** turnoId é nulo para o director. deveAlterarSenha bloqueia a API até a troca ser feita. */
public record Sessao(String token,
                     long utilizadorId,
                     String username,
                     Perfil perfil,
                     Long turnoId,
                     boolean deveAlterarSenha,
                     Instant expiraEm) {

    public boolean expirou() {
        return Instant.now().isAfter(expiraEm);
    }

    /** Cópia com nova data de expiração (usada para renovar a sessão a cada pedido). */
    public Sessao renovada(Instant novaExpiracao) {
        return new Sessao(token, utilizadorId, username, perfil, turnoId,
                deveAlterarSenha, novaExpiracao);
    }
}