package ao.isptec.caderneta.model;

/** Quem acede à aplicação. Herda o nome (e o contacto, que a tabela utilizador não guarda) de Pessoa. */
public class Utilizador extends Pessoa {

    private final long id;
    private final String username;
    private final String hashPalavraPasse;
    private final Perfil perfil;
    private final boolean activo;

    public Utilizador(long id, String nome, String username,
                      String hashPalavraPasse, Perfil perfil, boolean activo) {
        setNome(nome);
        this.id = id;
        this.username = username;
        this.hashPalavraPasse = hashPalavraPasse;
        this.perfil = perfil;
        this.activo = activo;
    }

    public long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getHashPalavraPasse() {
        return hashPalavraPasse;
    }

    public Perfil getPerfil() {
        return perfil;
    }

    public boolean isActivo() {
        return activo;
    }
}