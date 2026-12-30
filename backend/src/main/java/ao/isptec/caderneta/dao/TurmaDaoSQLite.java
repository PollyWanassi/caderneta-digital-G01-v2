
package ao.isptec.caderneta.dao;

import ao.isptec.caderneta.database.ConexaoBD;
import ao.isptec.caderneta.exception.NaoEncontradoException;
import ao.isptec.caderneta.exception.ValidacaoException;
import ao.isptec.caderneta.model.Turma;
import ao.isptec.caderneta.util.ErroHttp;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TurmaDaoSQLite implements TurmaDao {

    @Override
    public List<Turma> listarPorTurno(long turnoId) {
        String sql = """
                SELECT id, nome, ano_lectivo, turno_id, curso_id, classe_id
                FROM turma
                WHERE turno_id = ?
                ORDER BY nome
                """;

        List<Turma> turmas = new ArrayList<>();

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setLong(1, turnoId);

            try (ResultSet resultado = comando.executeQuery()) {
                while (resultado.next()) {
                    turmas.add(mapearTurma(resultado));
                }
            }

            return turmas;

        } catch (SQLException e) {
            throw converterErro(e);
        }
    }

    @Override
    public Optional<Turma> buscarPorId(long id) {
        String sql = """
                SELECT id, nome, ano_lectivo, turno_id, curso_id, classe_id
                FROM turma
                WHERE id = ?
                """;

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setLong(1, id);

            try (ResultSet resultado = comando.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(mapearTurma(resultado));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw converterErro(e);
        }
    }

    @Override
    public Turma guardar(
            String nome,
            String anoLectivo,
            long turnoId,
            long cursoId,
            long classeId) {

        String sql = """
                INSERT INTO turma
                (nome, ano_lectivo, turno_id, curso_id, classe_id)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando = conexao.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            preencherParametros(
                    comando, nome, anoLectivo, turnoId, cursoId, classeId
            );

            comando.executeUpdate();

            try (ResultSet resultado = comando.getGeneratedKeys()) {
                if (resultado.next()) {
                    return new Turma(
                            resultado.getLong(1),
                            nome,
                            anoLectivo,
                            turnoId,
                            cursoId,
                            classeId
                    );
                }
            }

            throw new ErroHttp(500, "Não foi possível obter o ID da turma.");

        } catch (SQLException e) {
            throw converterErro(e);
        }
    }

    @Override
    public Turma actualizar(
            long id,
            String nome,
            String anoLectivo,
            long turnoId,
            long cursoId,
            long classeId) {

        String sql = """
                UPDATE turma
                SET nome = ?, ano_lectivo = ?, turno_id = ?,
                    curso_id = ?, classe_id = ?
                WHERE id = ?
                """;

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            preencherParametros(
                    comando, nome, anoLectivo, turnoId, cursoId, classeId
            );
            comando.setLong(6, id);

            if (comando.executeUpdate() == 0) {
                throw new NaoEncontradoException("Turma não encontrada.");
            }

            return new Turma(
                    id, nome, anoLectivo, turnoId, cursoId, classeId
            );

        } catch (SQLException e) {
            throw converterErro(e);
        }
    }

    @Override
    public void eliminar(long id) {
        String verificarSql =
                "SELECT EXISTS (SELECT 1 FROM aluno WHERE turma_id = ?)";

        String eliminarSql = "DELETE FROM turma WHERE id = ?";

        try (Connection conexao = ConexaoBD.obterConexao()) {

            try (PreparedStatement verificar =
                         conexao.prepareStatement(verificarSql)) {

                verificar.setLong(1, id);

                try (ResultSet resultado = verificar.executeQuery()) {
                    if (resultado.next() && resultado.getInt(1) == 1) {
                        throw new ValidacaoException(
                                "turma",
                                "Não é possível remover esta turma porque existem alunos associados."
                        );
                    }
                }
            }

            try (PreparedStatement comando =
                         conexao.prepareStatement(eliminarSql)) {

                comando.setLong(1, id);

                if (comando.executeUpdate() == 0) {
                    throw new NaoEncontradoException("Turma não encontrada.");
                }
            }

        } catch (SQLException e) {
            throw converterErro(e);
        }
    }

    private void preencherParametros(
            PreparedStatement comando,
            String nome,
            String anoLectivo,
            long turnoId,
            long cursoId,
            long classeId) throws SQLException {

        comando.setString(1, nome);
        comando.setString(2, anoLectivo);
        comando.setLong(3, turnoId);
        comando.setLong(4, cursoId);
        comando.setLong(5, classeId);
    }

    private Turma mapearTurma(ResultSet resultado) throws SQLException {
        return new Turma(
                resultado.getLong("id"),
                resultado.getString("nome"),
                resultado.getString("ano_lectivo"),
                resultado.getLong("turno_id"),
                resultado.getLong("curso_id"),
                resultado.getLong("classe_id")
        );
    }

    private RuntimeException converterErro(SQLException e) {
        String mensagem = e.getMessage() == null
                ? ""
                : e.getMessage().toLowerCase();

        if (mensagem.contains("unique constraint")) {
            return new ValidacaoException(
                    "turma",
                    "Já existe uma turma com os mesmos dados neste turno."
            );
        }

        if (mensagem.contains("foreign key constraint")) {
            return new ValidacaoException(
                    "turma",
                    "Não é possível efectuar a operação porque existem associações inválidas ou dependentes."
            );
        }

        return new ErroHttp(500, "Erro ao aceder à base de dados.");
    }
}
