package ao.isptec.caderneta.service;

import ao.isptec.caderneta.dao.AlunoDao;
import ao.isptec.caderneta.exception.NaoEncontradoException;
import ao.isptec.caderneta.exception.ValidacaoException;
import ao.isptec.caderneta.model.Aluno;

import java.util.List;
import java.util.Optional;

public class AlunoService {

    private final AlunoDao alunoDao;

    public AlunoService(AlunoDao alunoDao) {
        this.alunoDao = alunoDao;
    }

    public Aluno guardar(Aluno aluno) {

        validarAluno(aluno);

        if (alunoDao.buscarPorNumeroProcesso(
                aluno.getNumeroProcesso()).isPresent()) {

            throw new ValidacaoException(
                    "numeroProcesso",
                    "Já existe um aluno com este número de processo."
            );
        }

        return alunoDao.guardar(aluno);
    }

    public List<Aluno> listarTodos() {
        return alunoDao.listarTodos();
    }

    public List<Aluno> listarPorTurno(long turnoId) {

        if (turnoId <= 0) {
            throw new ValidacaoException(
                    "turnoId",
                    "Seleccione um turno válido."
            );
        }

        return alunoDao.listarPorTurno(turnoId);
    }

    public Aluno buscarPorId(long id) {

        if (id <= 0) {
            throw new ValidacaoException(
                    "id",
                    "Identificador do aluno inválido."
            );
        }

        return alunoDao.buscarPorId(id)
                .orElseThrow(() ->
                        new NaoEncontradoException(
                                "Aluno não encontrado."
                        ));
    }

    public Aluno actualizar(long id, Aluno aluno) {

        if (id <= 0) {
            throw new ValidacaoException(
                    "id",
                    "Identificador do aluno inválido."
            );
        }

        validarAluno(aluno);

        Optional<Aluno> existente =
                alunoDao.buscarPorNumeroProcesso(
                        aluno.getNumeroProcesso());

        if (existente.isPresent()
                && existente.get().getId() != id) {

            throw new ValidacaoException(
                    "numeroProcesso",
                    "Este número de processo já pertence a outro aluno."
            );
        }

        return alunoDao.actualizar(id, aluno);
    }

    public void desactivar(long id) {

        if (id <= 0) {
            throw new ValidacaoException(
                    "id",
                    "Identificador do aluno inválido."
            );
        }

        buscarPorId(id);

        alunoDao.desactivar(id);
    }

    private void validarAluno(Aluno aluno) {

        if (aluno == null) {
            throw new ValidacaoException(
                    "aluno",
                    "Os dados do aluno são obrigatórios."
            );
        }

        if (aluno.getNome() == null
                || aluno.getNome().isBlank()) {

            throw new ValidacaoException(
                    "nome",
                    "Introduza o nome do aluno."
            );
        }

        if (aluno.getNumeroProcesso() == null
                || aluno.getNumeroProcesso().isBlank()) {

            throw new ValidacaoException(
                    "numeroProcesso",
                    "Introduza o número de processo."
            );
        }

        if (aluno.getDataNascimento() == null) {
            throw new ValidacaoException(
                    "dataNascimento",
                    "Introduza a data de nascimento."
            );
        }

        if (!aluno.getDataNascimento().isBefore(java.time.LocalDate.now())) {
            throw new ValidacaoException(
                    "dataNascimento",
                    "A data de nascimento tem de ser anterior a hoje."
            );
        }

        if (aluno.getSexo() == null
                || aluno.getSexo().isBlank()) {

            throw new ValidacaoException(
                    "sexo",
                    "Seleccione o sexo do aluno."
            );
        }

        if (aluno.getContacto() == null
                || aluno.getContacto().isBlank()) {

            throw new ValidacaoException(
                    "contacto",
                    "Introduza o contacto do aluno."
            );
        }

        if (!aluno.getContacto().matches("9\\d{8}")) {
            throw new ValidacaoException(
                    "contacto",
                    "Escreva 9 algarismos, começando por 9."
            );
        }

        if (aluno.getTurmaId() <= 0) {
            throw new ValidacaoException(
                    "turmaId",
                    "Seleccione uma turma válida."
            );
        }
    }
}
