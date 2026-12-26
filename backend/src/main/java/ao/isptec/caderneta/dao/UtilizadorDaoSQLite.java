package ao.isptec.caderneta.dao;

import ao.isptec.caderneta.database.ConexaoBD;
import ao.isptec.caderneta.exception.ValidacaoException;
import ao.isptec.caderneta.model.Perfil;
import ao.isptec.caderneta.model.Utilizador;
import ao.isptec.caderneta.util.ErroHttp;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UtilizadorDaoSQLite implements UtilizadorDao {

    private static final String COLUNAS =
            "id, nome, username, hash_palavra_passe, perfil, activo";

    @Override
    public List<Utilizador> listarTodos() {
        String sql = "SELECT " + COLUNAS + " FROM utilizador ORDER BY nome";

        List<Utilizador> utilizadores = new ArrayList<>();

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {

            while (resultado.next()) {
                utilizadores.add(mapear(resultado));
            }
            return utilizadores;

        } catch (SQLException e) {
            throw converterErro(e);
        }
    }

    @Override
    public Optional<Utilizador> buscarPorUsername(String username) {
        if (username == null) {
            return Optional.empty();
        }

        String sql = "SELECT " + COLUNAS + " FROM utilizador WHERE username = ?";

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, username.trim().toLowerCase());

            try (ResultSet resultado = comando.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(mapear(resultado));
                }
            }
            return Optional.empty();

        } catch (SQLException e) {
            throw converterErro(e);
        }
    }

    @Override
    public Utilizador guardar(String nome, String username,
                              String hashPalavraPasse, Perfil perfil) {
        String sql = "INSERT INTO utilizador (nome, username, hash_palavra_passe, perfil) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando = conexao.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            comando.setString(1, nome);
            comando.setString(2, username);
            comando.setString(3, hashPalavraPasse);
            comando.setString(4, perfil.name());
            comando.executeUpdate();

            try (ResultSet resultado = comando.getGeneratedKeys()) {
                if (resultado.next()) {
                    return new Utilizador(resultado.getLong(1), nome, username,
                            hashPalavraPasse, perfil, true);
                }
            }
            throw new ErroHttp(500, "Não foi possível obter o ID do utilizador.");

        } catch (SQLException e) {
            throw converterErro(e);
        }
    }

    @Override
    public long contar() {
        String sql = "SELECT COUNT(*) FROM utilizador";

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {

            return resultado.next() ? resultado.getLong(1) : 0;

        } catch (SQLException e) {
            throw converterErro(e);
        }
    }

    private Utilizador mapear(ResultSet r) throws SQLException {
        return new Utilizador(
                r.getLong("id"),
                r.getString("nome"),
                r.getString("username"),
                r.getString("hash_palavra_passe"),
                Perfil.valueOf(r.getString("perfil")),
                r.getInt("activo") == 1);
    }

    private RuntimeException converterErro(SQLException e) {
        String mensagem = e.getMessage() == null ? "" : e.getMessage().toLowerCase();

        if (mensagem.contains("unique constraint")) {
            return new ValidacaoException("username", "Esse nome de utilizador já existe.");
        }
        // O detalhe fica só no servidor
        System.err.println("Erro na base de dados (utilizador): " + e.getMessage());
        return new ErroHttp(500, "Erro ao aceder à base de dados.");
    }
}