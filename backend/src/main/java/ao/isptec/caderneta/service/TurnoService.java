
package ao.isptec.caderneta.service;

import ao.isptec.caderneta.dao.TurnoDao;
import ao.isptec.caderneta.exception.NaoEncontradoException;
import ao.isptec.caderneta.exception.ValidacaoException;
import ao.isptec.caderneta.model.Turno;

import java.util.List;

public class TurnoService {

    private final TurnoDao turnos;

    public TurnoService(TurnoDao turnos) {
        this.turnos = turnos;
    }

    public List<Turno> listarTodos() {
        return turnos.listarTodos();
    }

    public Turno buscarPorId(long id) {
        validarId(id);

        return turnos.buscarPorId(id)
                .orElseThrow(() ->
                        new NaoEncontradoException("Turno não encontrado."));
    }

    public Turno guardar(String nome) {
        String nomeValidado = validarNome(nome);
        return turnos.guardar(nomeValidado);
    }

    public Turno actualizar(long id, String nome) {
        validarId(id);

        String nomeValidado = validarNome(nome);

        // Confirma que o turno existe antes de actualizar.
        buscarPorId(id);

        return turnos.actualizar(id, nomeValidado);
    }

    public void eliminar(long id) {
        validarId(id);

        // Confirma que o turno existe antes de eliminar.
        buscarPorId(id);

        turnos.eliminar(id);
    }

    private String validarNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new ValidacaoException(
                    "nome",
                    "O nome do turno é obrigatório."
            );
        }

        String nomeLimpo = nome.trim();

        if (nomeLimpo.length() > 100) {
            throw new ValidacaoException(
                    "nome",
                    "O nome do turno não pode ultrapassar 100 caracteres."
            );
        }

        return nomeLimpo;
    }

    private void validarId(long id) {
        if (id <= 0) {
            throw new ValidacaoException(
                    "id",
                    "O identificador do turno é inválido."
            );
        }
    }
}
