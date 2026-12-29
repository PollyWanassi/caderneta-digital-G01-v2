package ao.isptec.caderneta.service;

import ao.isptec.caderneta.dao.CursoDao;
import ao.isptec.caderneta.exception.NaoEncontradoException;
import ao.isptec.caderneta.exception.ValidacaoException;
import ao.isptec.caderneta.model.Curso;

import java.util.List;

public class CursoService {

    private final CursoDao cursos;

    public CursoService(CursoDao cursos) {
        this.cursos = cursos;
    }

    public List<Curso> listarTodos() {
        return cursos.listarTodos();
    }

    public Curso buscarPorId(long id) {
        validarId(id);

        return cursos.buscarPorId(id)
                .orElseThrow(() ->
                        new NaoEncontradoException("Curso não encontrado."));
    }

    public Curso guardar(String nome) {
        return cursos.guardar(validarNome(nome));
    }

    public Curso actualizar(long id, String nome) {
        validarId(id);
        String nomeValidado = validarNome(nome);
        buscarPorId(id);

        return cursos.actualizar(id, nomeValidado);
    }

    public void eliminar(long id) {
        validarId(id);
        buscarPorId(id);
        cursos.eliminar(id);
    }

    private String validarNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new ValidacaoException(
                    "nome",
                    "O nome do curso é obrigatório."
            );
        }

        String nomeLimpo = nome.trim();

        if (nomeLimpo.length() > 100) {
            throw new ValidacaoException(
                    "nome",
                    "O nome do curso não pode ultrapassar 100 caracteres."
            );
        }

        return nomeLimpo;
    }

    private void validarId(long id) {
        if (id <= 0) {
            throw new ValidacaoException(
                    "id",
                    "O identificador do curso é inválido."
            );
        }
    }
}