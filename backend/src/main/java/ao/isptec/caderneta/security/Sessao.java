package ao.isptec.caderneta.security;

import ao.isptec.caderneta.model.Perfil;

import java.time.Instant;

public record Sessao(String token,
                     long utilizadorId,
                     String username,
                     Perfil perfil,
                     Instant expiraEm) {

    public boolean expirou() {
        return Instant.now().isAfter(expiraEm);
    }

    /** Cópia com nova data de expiração (usada para renovar a sessão a cada pedido). */
    public Sessao renovada(Instant novaExpiracao) {
        return new Sessao(token, utilizadorId, username, perfil, novaExpiracao);
    }
}