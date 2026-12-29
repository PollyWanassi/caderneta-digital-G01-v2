package ao.isptec.caderneta.service;

import ao.isptec.caderneta.dao.ClasseDao;
import ao.isptec.caderneta.exception.NaoEncontradoException;
import ao.isptec.caderneta.exception.ValidacaoException;
import ao.isptec.caderneta.model.Classe;

import java.util.List;

public class ClasseService {

    private final ClasseDao classes;

    public ClasseService(ClasseDao classes) {
        this.classes = classes;
    }

    public List<Classe> listarTodos() {
        return classes.listarTodos();
    }

    public Classe buscarPorId(long id) {
        validarId(id);

        return classes.buscarPorId(id)
                .orElseThrow(() ->
                        new NaoEncontradoException("Classe não encontrada."));
    }

    public Classe guardar(String nome) {
        return classes.guardar(validarNome(nome));
    }

    public Classe actualizar(long id, String nome) {
        validarId(id);
        String nomeValidado = validarNome(nome);
        buscarPorId(id);

        return classes.actualizar(id, nomeValidado);
    }

    public void eliminar(long id) {
        validarId(id);
        buscarPorId(id);
        classes.eliminar(id);
    }

    private String validarNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new ValidacaoException(
                    "nome",
                    "O nome da classe é obrigatório."
            );
        }

        String nomeLimpo = nome.trim();

        if (nomeLimpo.length() > 100) {
            throw new ValidacaoException(
                    "nome",
                    "O nome da classe não pode ultrapassar 100 caracteres."
            );
        }

        return nomeLimpo;
    }

    private void validarId(long id) {
        if (id <= 0) {
            throw new ValidacaoException(
                    "id",
                    "O identificador da classe é inválido."
            );
        }
    }
}