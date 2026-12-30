package ao.isptec.caderneta.service;

import ao.isptec.caderneta.dao.MedidaDao;
import ao.isptec.caderneta.exception.NaoEncontradoException;
import ao.isptec.caderneta.exception.ValidacaoException;
import ao.isptec.caderneta.model.Medida;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class MedidaService {

    private final MedidaDao medidaDao;

    public MedidaService(MedidaDao medidaDao) {
        this.medidaDao = medidaDao;
    }

    public Medida guardar(Medida medida) {

        validarMedida(medida);

        return medidaDao.guardar(medida);
    }

    public List<Medida> listarTodos() {
        return medidaDao.listarTodos();
    }

    public List<Medida> listarPorAluno(long alunoId) {

        if (alunoId <= 0) {
            throw new ValidacaoException(
                    "alunoId",
                    "Seleccione um aluno válido."
            );
        }

        return medidaDao.listarPorAluno(alunoId);
    }

    public List<Medida> listarPorOcorrencia(long ocorrenciaId) {

        if (ocorrenciaId <= 0) {
            throw new ValidacaoException(
                    "ocorrenciaId",
                    "Seleccione uma ocorrência válida."
            );
        }

        return medidaDao.listarPorOcorrencia(ocorrenciaId);
    }

    public Medida buscarPorId(long id) {

        if (id <= 0) {
            throw new ValidacaoException(
                    "id",
                    "Identificador da medida inválido."
            );
        }

        return medidaDao.buscarPorId(id)
                .orElseThrow(() ->
                        new NaoEncontradoException(
                                "Medida não encontrada."
                        ));
    }

    public Medida actualizar(long id, Medida medida) {

        if (id <= 0) {
            throw new ValidacaoException(
                    "id",
                    "Identificador da medida inválido."
            );
        }

        validarMedida(medida);

        return medidaDao.actualizar(id, medida);
    }

    public void remover(long id) {

        if (id <= 0) {
            throw new ValidacaoException(
                    "id",
                    "Identificador da medida inválido."
            );
        }

        buscarPorId(id);

        medidaDao.remover(id);
    }

    public Medida marcarCumprida(long id) {

        Medida medida = buscarPorId(id);

        medida.marcarCumprida();

        return medidaDao.actualizar(id, medida);
    }

    private void validarMedida(Medida medida) {

        if (medida == null) {
            throw new ValidacaoException(
                    "medida",
                    "Os dados da medida são obrigatórios."
            );
        }

        if (medida.getOcorrenciaId() <= 0) {
            throw new ValidacaoException(
                    "ocorrenciaId",
                    "Seleccione uma ocorrência válida."
            );
        }

        if (medida.getAlunoId() <= 0) {
            throw new ValidacaoException(
                    "alunoId",
                    "Seleccione um aluno válido."
            );
        }

        if (medida.getDescricao() == null
                || medida.getDescricao().isBlank()) {

            throw new ValidacaoException(
                    "descricao",
                    "Introduza a descrição da medida."
            );
        }

        if (medida.getDecisao() == null
                || medida.getDecisao().isBlank()) {

            throw new ValidacaoException(
                    "decisao",
                    "Introduza a decisão."
            );
        }

        if (medida.getDataDecisao() == null) {

            throw new ValidacaoException(
                    "dataDecisao",
                    "Introduza a data da decisão."
            );
        }

        if (medida.getPrazo() == null) {

            throw new ValidacaoException(
                    "prazo",
                    "Introduza o prazo da medida."
            );
        }

        if (medida.getPrazo()
                .isBefore(medida.getDataDecisao())) {

            throw new ValidacaoException(
                    "prazo",
                    "O prazo não pode ser anterior à data da decisão."
            );
        }

        if (medida.getEstado() == null
                || medida.getEstado().isBlank()) {

            throw new ValidacaoException(
                    "estado",
                    "Introduza o estado da medida."
            );
        }
    }
}