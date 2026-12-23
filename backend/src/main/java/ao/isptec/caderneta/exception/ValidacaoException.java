package ao.isptec.caderneta.exception;

/**
 * Excepção utilizada quando os dados introduzidos
 * pelo utilizador não respeitam as regras de validação.
 */
public class ValidacaoException extends RuntimeException {

    private final String campo;

    public ValidacaoException(String mensagem) {
        super(mensagem);
        this.campo = null;
    }

    public ValidacaoException(String campo, String mensagem) {
        super(mensagem);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}
