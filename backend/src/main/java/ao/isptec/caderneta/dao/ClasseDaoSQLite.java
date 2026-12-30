package ao.isptec.caderneta.dao;

import ao.isptec.caderneta.database.ConexaoBD;
import ao.isptec.caderneta.exception.NaoEncontradoException;
import ao.isptec.caderneta.exception.ValidacaoException;
import ao.isptec.caderneta.model.Classe;
import ao.isptec.caderneta.util.ErroHttp;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClasseDaoSQLite implements ClasseDao {

    @Override
    public List<Classe> listarTodos() {
        String sql = "SELECT id, nome FROM classe ORDER BY nome";
        List<Classe> classes = new ArrayList<>();

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {

            while (resultado.next()) {
                classes.add(new Classe(
                        resultado.getLong("id"),
                        resultado.getString("nome")
                ));
            }

            return classes;

        } catch (SQLException e) {
            throw converterErro(e);
        }
    }

    @Override
    public Optional<Classe> buscarPorId(long id) {
        String sql = "SELECT id, nome FROM classe WHERE id = ?";

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setLong(1, id);

            try (ResultSet resultado = comando.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(new Classe(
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
    public Classe guardar(String nome) {
        String sql = "INSERT INTO classe (nome) VALUES (?)";

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando = conexao.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            comando.setString(1, nome);
            comando.executeUpdate();

            try (ResultSet resultado = comando.getGeneratedKeys()) {
                if (resultado.next()) {
                    return new Classe(resultado.getLong(1), nome);
                }
            }

            throw new ErroHttp(500, "Não foi possível obter o ID da classe.");

        } catch (SQLException e) {
            throw converterErro(e);
        }
    }

    @Override
    public Classe actualizar(long id, String nome) {
        String sql = "UPDATE classe SET nome = ? WHERE id = ?";

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, nome);
            comando.setLong(2, id);

            if (comando.executeUpdate() == 0) {
                throw new NaoEncontradoException("Classe não encontrada.");
            }

            return new Classe(id, nome);

        } catch (SQLException e) {
            throw converterErro(e);
        }
    }

    @Override
    public void eliminar(long id) {
        String sql = "DELETE FROM classe WHERE id = ?";

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setLong(1, id);

            if (comando.executeUpdate() == 0) {
                throw new NaoEncontradoException("Classe não encontrada.");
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
                    "Já existe uma classe com esse nome."
            );
        }

        if (mensagem.contains("foreign key constraint")) {
            return new ValidacaoException(
                    "classe",
                    "Não é possível eliminar esta classe porque está associada a uma ou mais turmas."
            );
        }

        return new ErroHttp(500, "Erro ao aceder à base de dados.");
    }
}