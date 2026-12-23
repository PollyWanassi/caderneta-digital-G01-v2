package ao.isptec.caderneta.exception;

/**
 * Excepção utilizada quando um recurso solicitado
 * não existe ou não foi encontrado.
 */
public class NaoEncontradoException extends RuntimeException {

    public NaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
