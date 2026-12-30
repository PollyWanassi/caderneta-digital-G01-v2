package ao.isptec.caderneta.dao;

import ao.isptec.caderneta.database.ConexaoBD;
import ao.isptec.caderneta.exception.NaoEncontradoException;
import ao.isptec.caderneta.exception.ValidacaoException;
import ao.isptec.caderneta.model.Medida;
import ao.isptec.caderneta.util.ErroHttp;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MedidaDaoSQLite implements MedidaDao {

    private static final String CAMPOS =
            "SELECT m.id, m.ocorrencia_id, m.aluno_id, " +
            "m.descricao, m.decisao, m.data_decisao, " +
            "m.prazo, m.estado, m.data_cumprimento " +
            "FROM medida m ";

    @Override
    public Medida guardar(Medida medida) {

        String sql = """
                INSERT INTO medida
                (ocorrencia_id, aluno_id, descricao, decisao,
                 data_decisao, prazo, estado, data_cumprimento)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando =
                     conexao.prepareStatement(
                             sql,
                             java.sql.Statement.RETURN_GENERATED_KEYS)) {

            preencherParametros(comando, medida);

            comando.executeUpdate();

            try (ResultSet resultado = comando.getGeneratedKeys()) {

                if (resultado.next()) {

                    return new Medida(
                            resultado.getLong(1),
                            medida.getOcorrenciaId(),
                            medida.getAlunoId(),
                            medida.getDescricao(),
                            medida.getDecisao(),
                            medida.getDataDecisao(),
                            medida.getPrazo(),
                            medida.getEstado(),
                            medida.getDataCumprimento()
                    );
                }
            }

            throw new ErroHttp(
                    500,
                    "Não foi possível obter o ID da medida."
            );

        } catch (SQLException e) {
            throw converterErro(e);
        }
    }

    @Override
    public List<Medida> listarTodos() {

        String sql = CAMPOS +
                "ORDER BY m.data_decisao DESC";

        List<Medida> medidas = new ArrayList<>();

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando =
                     conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {

            while (resultado.next()) {
                medidas.add(mapearMedida(resultado));
            }

            return medidas;

        } catch (SQLException e) {
            throw converterErro(e);
        }
    }

    @Override
    public List<Medida> listarPorAluno(long alunoId) {

        String sql = CAMPOS +
                "WHERE m.aluno_id = ? " +
                "ORDER BY m.data_decisao DESC";

        List<Medida> medidas = new ArrayList<>();

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando =
                     conexao.prepareStatement(sql)) {

            comando.setLong(1, alunoId);

            try (ResultSet resultado = comando.executeQuery()) {

                while (resultado.next()) {
                    medidas.add(mapearMedida(resultado));
                }
            }

            return medidas;

        } catch (SQLException e) {
            throw converterErro(e);
        }
    }

    @Override
    public List<Medida> listarPorOcorrencia(long ocorrenciaId) {

        String sql = CAMPOS +
                "WHERE m.ocorrencia_id = ? " +
                "ORDER BY m.data_decisao DESC";

        List<Medida> medidas = new ArrayList<>();

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando =
                     conexao.prepareStatement(sql)) {

            comando.setLong(1, ocorrenciaId);

            try (ResultSet resultado = comando.executeQuery()) {

                while (resultado.next()) {
                    medidas.add(mapearMedida(resultado));
                }
            }

            return medidas;

        } catch (SQLException e) {
            throw converterErro(e);
        }
    }

    @Override
    public Optional<Medida> buscarPorId(long id) {

        String sql = CAMPOS +
                "WHERE m.id = ?";

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando =
                     conexao.prepareStatement(sql)) {

            comando.setLong(1, id);

            try (ResultSet resultado = comando.executeQuery()) {

                if (resultado.next()) {
                    return Optional.of(mapearMedida(resultado));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw converterErro(e);
        }
    }

    @Override
    public Medida actualizar(long id, Medida medida) {

        String sql = """
                UPDATE medida
                SET ocorrencia_id = ?,
                    aluno_id = ?,
                    descricao = ?,
                    decisao = ?,
                    data_decisao = ?,
                    prazo = ?,
                    estado = ?,
                    data_cumprimento = ?
                WHERE id = ?
                """;

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando =
                     conexao.prepareStatement(sql)) {

            preencherParametros(comando, medida);
            comando.setLong(9, id);

            int linhas = comando.executeUpdate();

            if (linhas == 0) {
                throw new NaoEncontradoException(
                        "Medida não encontrada."
                );
            }

            return new Medida(
                    id,
                    medida.getOcorrenciaId(),
                    medida.getAlunoId(),
                    medida.getDescricao(),
                    medida.getDecisao(),
                    medida.getDataDecisao(),
                    medida.getPrazo(),
                    medida.getEstado(),
                    medida.getDataCumprimento()
            );

        } catch (SQLException e) {
            throw converterErro(e);
        }
    }

    @Override
    public void remover(long id) {

        String sql =
                "DELETE FROM medida WHERE id = ?";

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando =
                     conexao.prepareStatement(sql)) {

            comando.setLong(1, id);

            int linhas = comando.executeUpdate();

            if (linhas == 0) {
                throw new NaoEncontradoException(
                        "Medida não encontrada."
                );
            }

        } catch (SQLException e) {
            throw converterErro(e);
        }
    }

    private void preencherParametros(
            PreparedStatement comando,
            Medida medida) throws SQLException {

        comando.setLong(1, medida.getOcorrenciaId());
        comando.setLong(2, medida.getAlunoId());
        comando.setString(3, medida.getDescricao());
        comando.setString(4, medida.getDecisao());
        comando.setString(5, medida.getDataDecisao().toString());
        comando.setString(6, medida.getPrazo().toString());
        comando.setString(7, medida.getEstado());

        if (medida.getDataCumprimento() == null) {
            comando.setNull(8, java.sql.Types.VARCHAR);
        } else {
            comando.setString(
                    8,
                    medida.getDataCumprimento().toString()
            );
        }
    }

    private Medida mapearMedida(ResultSet resultado)
            throws SQLException {

        String dataCumprimento =
                resultado.getString("data_cumprimento");

        return new Medida(
                resultado.getLong("id"),
                resultado.getLong("ocorrencia_id"),
                resultado.getLong("aluno_id"),
                resultado.getString("descricao"),
                resultado.getString("decisao"),
                LocalDate.parse(
                        resultado.getString("data_decisao")
                ),
                LocalDate.parse(
                        resultado.getString("prazo")
                ),
                resultado.getString("estado"),
                dataCumprimento == null
                        ? null
                        : LocalDate.parse(dataCumprimento)
        );
    }

    private RuntimeException converterErro(SQLException e) {

        String mensagem = e.getMessage() == null
                ? ""
                : e.getMessage().toLowerCase();

        if (mensagem.contains("foreign key constraint")) {

            return new ValidacaoException(
                    "medida",
                    "O aluno ou a ocorrência seleccionada não existe."
            );
        }

        return new ErroHttp(
                500,
                "Erro ao aceder à base de dados."
        );
    }
}