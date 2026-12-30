package ao.isptec.caderneta.model;

/** Quem acede à aplicação. Só o coordenador tem turno; o director fica com turno nulo. */
public class Utilizador extends Pessoa {

    private final long id;
    private final String username;
    private final String hashPalavraPasse;
    private final Perfil perfil;
    private final boolean activo;
    private final Long turnoId;
    private final String turnoNome;
    private final boolean deveAlterarSenha;

    public Utilizador(long id, String nome, String username, String hashPalavraPasse,
                      Perfil perfil, boolean activo, Long turnoId, String turnoNome,
                      boolean deveAlterarSenha) {
        super(nome, null, null, null);   // o utilizador não guarda data de nascimento, sexo nem contacto

        this.id = id;
        this.username = username;
        this.hashPalavraPasse = hashPalavraPasse;
        this.perfil = perfil;
        this.activo = activo;
        this.turnoId = turnoId;
        this.turnoNome = turnoNome;
        this.deveAlterarSenha = deveAlterarSenha;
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

    public Long getTurnoId() {
        return turnoId;
    }

    public String getTurnoNome() {
        return turnoNome;
    }

    /** Verdadeiro enquanto o dono da conta não trocar a palavra-passe temporária. */
    public boolean isDeveAlterarSenha() {
        return deveAlterarSenha;
    }
}