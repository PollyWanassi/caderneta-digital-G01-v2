
package ao.isptec.caderneta.dao;

import ao.isptec.caderneta.database.ConexaoBD;
import ao.isptec.caderneta.exception.NaoEncontradoException;
import ao.isptec.caderneta.exception.ValidacaoException;
import ao.isptec.caderneta.model.Turno;
import ao.isptec.caderneta.util.ErroHttp;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TurnoDaoSQLite implements TurnoDao {

    @Override
    public List<Turno> listarTodos() {
        String sql = "SELECT id, nome FROM turno ORDER BY nome";

        List<Turno> turnos = new ArrayList<>();

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {

            while (resultado.next()) {
                turnos.add(new Turno(
                        resultado.getLong("id"),
                        resultado.getString("nome")
                ));
            }

            return turnos;

        } catch (SQLException e) {
            throw converterErro(e);
        }
    }

    @Override
    public Optional<Turno> buscarPorId(long id) {
        String sql = "SELECT id, nome FROM turno WHERE id = ?";

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setLong(1, id);

            try (ResultSet resultado = comando.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(new Turno(
                            resultado.getLong("id"),
                            resultado.getString("nome")
                    ));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw converterErro(e);
        }
    }

    @Override
    public Turno guardar(String nome) {
        String sql = "INSERT INTO turno (nome) VALUES (?)";

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando = conexao.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            comando.setString(1, nome);
            comando.executeUpdate();

            try (ResultSet resultado = comando.getGeneratedKeys()) {
                if (resultado.next()) {
                    return new Turno(resultado.getLong(1), nome);
                }
            }

            throw new ErroHttp(500, "Não foi possível obter o ID do turno.");

        } catch (SQLException e) {
            throw converterErro(e);
        }
    }

    @Override
    public Turno actualizar(long id, String nome) {
        String sql = "UPDATE turno SET nome = ? WHERE id = ?";

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, nome);
            comando.setLong(2, id);

            int linhas = comando.executeUpdate();

            if (linhas == 0) {
                throw new NaoEncontradoException("Turno não encontrado.");
            }

            return new Turno(id, nome);

        } catch (SQLException e) {
            throw converterErro(e);
        }
    }

    @Override
    public void eliminar(long id) {
        String sqlVerificar = """
                SELECT
                    EXISTS (
                        SELECT 1 FROM turno
                        WHERE id = ? AND coordenador_id IS NOT NULL
                    ) AS tem_coordenador,
                    EXISTS (
                        SELECT 1 FROM turma
                        WHERE turno_id = ?
                    ) AS tem_turmas
                """;

        String sqlEliminar = "DELETE FROM turno WHERE id = ?";

        try (Connection conexao = ConexaoBD.obterConexao()) {

            try (PreparedStatement verificar =
                        conexao.prepareStatement(sqlVerificar)) {

                verificar.setLong(1, id);
                verificar.setLong(2, id);

                try (ResultSet resultado = verificar.executeQuery()) {

                    if (!resultado.next()) {
                        throw new NaoEncontradoException(
                                "Turno não encontrado."
                        );
                    }

                    if (resultado.getInt("tem_coordenador") == 1) {
                        throw new ValidacaoException(
                                "turno",
                                "Não é possível eliminar este turno porque tem um coordenador associado."
                        );
                    }

                    if (resultado.getInt("tem_turmas") == 1) {
                        throw new ValidacaoException(
                                "turno",
                                "Não é possível eliminar este turno porque existem turmas associadas."
                        );
                    }
                }
            }

            try (PreparedStatement eliminar =
                        conexao.prepareStatement(sqlEliminar)) {

                eliminar.setLong(1, id);

                int linhas = eliminar.executeUpdate();

                if (linhas == 0) {
                    throw new NaoEncontradoException(
                            "Turno não encontrado."
                    );
                }
            }

        } catch (SQLException e) {
            throw converterErro(e);
        }
    }


   private RuntimeException converterErro(SQLException e) {
        e.printStackTrace();

        String mensagem = e.getMessage() == null
                ? ""
                : e.getMessage().toLowerCase();

        if (mensagem.contains("unique constraint")) {
            return new ValidacaoException(
                    "nome",
                    "Já existe um turno com esse nome."
            );
        }

        if (mensagem.contains("foreign key constraint")) {
            return new ValidacaoException(
                    "turno",
                    "Não é possível eliminar este turno porque está associado a utilizadores ou turmas."
            );
        }

        return new ErroHttp(
                500,
                "Erro ao aceder à base de dados."
        );
    }
}
