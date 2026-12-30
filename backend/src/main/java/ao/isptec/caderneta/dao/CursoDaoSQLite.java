package ao.isptec.caderneta.dao;

import ao.isptec.caderneta.database.ConexaoBD;
import ao.isptec.caderneta.exception.NaoEncontradoException;
import ao.isptec.caderneta.exception.ValidacaoException;
import ao.isptec.caderneta.model.Curso;
import ao.isptec.caderneta.util.ErroHttp;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CursoDaoSQLite implements CursoDao {

    @Override
    public List<Curso> listarTodos() {
        String sql = "SELECT id, nome FROM curso ORDER BY nome";
        List<Curso> cursos = new ArrayList<>();

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {

            while (resultado.next()) {
                cursos.add(new Curso(
                        resultado.getLong("id"),
                        resultado.getString("nome")
                ));
            }

            return cursos;

        } catch (SQLException e) {
            throw converterErro(e);
        }
    }

    @Override
    public Optional<Curso> buscarPorId(long id) {
        String sql = "SELECT id, nome FROM curso WHERE id = ?";

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setLong(1, id);

            try (ResultSet resultado = comando.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(new Curso(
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
    public Curso guardar(String nome) {
        String sql = "INSERT INTO curso (nome) VALUES (?)";

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando = conexao.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            comando.setString(1, nome);
            comando.executeUpdate();

            try (ResultSet resultado = comando.getGeneratedKeys()) {
                if (resultado.next()) {
                    return new Curso(resultado.getLong(1), nome);
                }
            }

            throw new ErroHttp(500, "Não foi possível obter o ID do curso.");

        } catch (SQLException e) {
            throw converterErro(e);
        }
    }

    @Override
    public Curso actualizar(long id, String nome) {
        String sql = "UPDATE curso SET nome = ? WHERE id = ?";

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, nome);
            comando.setLong(2, id);

            if (comando.executeUpdate() == 0) {
                throw new NaoEncontradoException("Curso não encontrado.");
            }

            return new Curso(id, nome);

        } catch (SQLException e) {
            throw converterErro(e);
        }
    }

    @Override
    public void eliminar(long id) {
        String sql = "DELETE FROM curso WHERE id = ?";

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setLong(1, id);

            if (comando.executeUpdate() == 0) {
                throw new NaoEncontradoException("Curso não encontrado.");
            }

        } catch (SQLException e) {
            throw converterErro(e);
        }
    }

    private RuntimeException converterErro(SQLException e) {
        String mensagem = e.getMessage() == null
                ? ""
                : e.getMessage().toLowerCase();

        if (mensagem.contains("unique constraint")) {
            return new ValidacaoException(
                    "nome",
                    "Já existe um curso com esse nome."
            );
        }

        if (mensagem.contains("foreign key constraint")) {
            return new ValidacaoException(
                    "curso",
                    "Não é possível eliminar este curso porque está associado a uma ou mais turmas."
            );
        }

        return new ErroHttp(500, "Erro ao aceder à base de dados.");
    }
}