package ao.isptec.caderneta.exception;

/**
 * Excepção utilizada quando um utilizador
 * não tem autorização para executar uma operação.
 */
public class AcessoNegadoException extends RuntimeException {

    public AcessoNegadoException(String mensagem) {
        super(mensagem);
    }
}
