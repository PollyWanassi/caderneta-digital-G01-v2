package ao.isptec.caderneta.model;

import ao.isptec.caderneta.exception.ValidacaoException;

/**
 * Classe-base (herança): o que uma pessoa tem em comum.
 * O Utilizador herda daqui, e o Aluno e o Encarregado também vão herdar.
 * É abstract: nunca se cria uma Pessoa solta.
 */
public abstract class Pessoa {

    private String nome;
    private String contacto;

    /** Valida o nome e devolve-o sem espaços nas pontas. */
    public static String validarNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new ValidacaoException("nome", "O nome é obrigatório.");
        }
        String limpo = nome.trim();
        if (limpo.length() > 100) {
            throw new ValidacaoException("nome", "O nome não pode ter mais de 100 caracteres.");
        }
        return limpo;
    }

    public String getNome() {
        return nome;
    }

    public final void setNome(String nome) {
        this.nome = validarNome(nome);
    }

    public String getContacto() {
        return contacto;
    }

    /** Opcional: vazio fica guardado como null. */
    public final void setContacto(String contacto) {
        if (contacto == null || contacto.isBlank()) {
            this.contacto = null;
            return;
        }
        String limpo = contacto.trim();
        if (limpo.length() > 30) {
            throw new ValidacaoException("contacto", "O contacto não pode ter mais de 30 caracteres.");
        }
        this.contacto = limpo;
    }
}