package ao.isptec.caderneta.security;

import org.mindrot.jbcrypt.BCrypt;

public final class HashSenha {

    private static final int CUSTO = 12;

    private HashSenha() {
    }

    public static String gerar(String senha) {
        if (senha == null || senha.isEmpty()) {
            throw new IllegalArgumentException("A palavra-passe é obrigatória.");
        }
        return BCrypt.hashpw(senha, BCrypt.gensalt(CUSTO));
    }

    public static boolean verificar(String senha, String guardado) {
        if (senha == null || guardado == null) {
            return false;
        }
        try {
            return BCrypt.checkpw(senha, guardado);
        } catch (IllegalArgumentException e) {
            return false;   // hash estragado: nunca deve rebentar o servidor
        }
    }
}