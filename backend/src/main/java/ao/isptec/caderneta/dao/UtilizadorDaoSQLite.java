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
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UtilizadorDaoSQLite implements UtilizadorDao {

    // LEFT JOIN: o director não tem turno e tem de aparecer na mesma
    private static final String SELECT =
            "SELECT u.id, u.nome, u.username, u.hash_palavra_passe, u.perfil, u.activo, "
            + "u.turno_id, t.nome AS turno_nome "
            + "FROM utilizador u LEFT JOIN turno t ON t.id = u.turno_id ";

    @Override
    public List<Utilizador> listarTodos() {
        String sql = SELECT + "ORDER BY u.nome";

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

        String sql = SELECT + "WHERE u.username = ?";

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
    public Utilizador guardar(String nome, String username, String hashPalavraPasse,
                              Perfil perfil, Long turnoId) {
        String sql = "INSERT INTO utilizador "
                + "(nome, username, hash_palavra_passe, perfil, turno_id) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, nome);
            comando.setString(2, username);
            comando.setString(3, hashPalavraPasse);
            comando.setString(4, perfil.name());
            if (turnoId == null) {
                comando.setNull(5, Types.INTEGER);
            } else {
                comando.setLong(5, turnoId);
            }
            comando.executeUpdate();

        } catch (SQLException e) {
            throw converterErro(e);
        }

        // Volta a ler, para trazer também o nome do turno
        return buscarPorUsername(username)
                .orElseThrow(() -> new ErroHttp(500, "Não foi possível ler o utilizador criado."));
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
        long turno = r.getLong("turno_id");
        Long turnoId = r.wasNull() ? null : turno;

        return new Utilizador(
                r.getLong("id"),
                r.getString("nome"),
                r.getString("username"),
                r.getString("hash_palavra_passe"),
                Perfil.valueOf(r.getString("perfil")),
                r.getInt("activo") == 1,
                turnoId,
                r.getString("turno_nome"));
    }

    private RuntimeException converterErro(SQLException e) {
        String mensagem = e.getMessage() == null ? "" : e.getMessage().toLowerCase();

        if (mensagem.contains("unique constraint")) {
            return new ValidacaoException("username", "Esse nome de utilizador já existe.");
        }
        if (mensagem.contains("foreign key constraint")) {
            return new ValidacaoException("turno_id",
                    "O turno escolhido não existe. Escolha outro turno.");
        }
        // O detalhe fica só no servidor
        System.err.println("Erro na base de dados (utilizador): " + e.getMessage());
        return new ErroHttp(500, "Erro ao aceder à base de dados.");
    }
}