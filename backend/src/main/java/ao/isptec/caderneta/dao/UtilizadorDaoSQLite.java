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

    // O turno aponta para o coordenador (turno.coordenador_id), por isso o JOIN é por esse lado.
    // LEFT JOIN: o director não tem turno e tem de aparecer na mesma.
    private static final String SELECT =
            "SELECT u.id, u.nome, u.username, u.hash_palavra_passe, u.perfil, u.activo, "
            + "u.deve_alterar_senha, t.id AS turno_id, t.nome AS turno_nome "
            + "FROM utilizador u LEFT JOIN turno t ON t.coordenador_id = u.id ";

    @Override
    public List<Utilizador> listarTodos() {
        return consultar("ORDER BY u.nome");
    }

    @Override
    public List<Utilizador> listarPorPerfil(Perfil perfil) {
        return consultar("WHERE u.perfil = ? ORDER BY u.nome", perfil.name());
    }

    @Override
    public Optional<Utilizador> buscarPorId(long id) {
        return consultar("WHERE u.id = ?", id).stream().findFirst();
    }

    @Override
    public Optional<Utilizador> buscarPorUsername(String username) {
        if (username == null) {
            return Optional.empty();
        }
        return consultar("WHERE u.username = ?", username.trim().toLowerCase())
                .stream().findFirst();
    }

    @Override
    public Utilizador guardar(String nome, String username, String hashPalavraPasse,
                              Perfil perfil, Long turnoId, boolean deveAlterarSenha) {
        String sql = "INSERT INTO utilizador "
                + "(nome, username, hash_palavra_passe, perfil, deve_alterar_senha) "
                + "VALUES (?, ?, ?, ?, ?)";

        // Duas escritas numa transacção: ou ficam as duas, ou nenhuma
        try (Connection conexao = ConexaoBD.obterConexao()) {
            conexao.setAutoCommit(false);

            try {
                long novoId;

                try (PreparedStatement comando = conexao.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {
                    comando.setString(1, nome);
                    comando.setString(2, username);
                    comando.setString(3, hashPalavraPasse);
                    comando.setString(4, perfil.name());
                    comando.setInt(5, deveAlterarSenha ? 1 : 0);
                    comando.executeUpdate();

                    try (ResultSet chaves = comando.getGeneratedKeys()) {
                        if (!chaves.next()) {
                            throw new ErroHttp(500, "Não foi possível obter o ID do utilizador.");
                        }
                        novoId = chaves.getLong(1);
                    }
                }

                if (turnoId != null) {
                    associarTurno(conexao, novoId, turnoId);
                }

                conexao.commit();

            } catch (SQLException | RuntimeException e) {
                conexao.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw converterErro(e);
        }

        // Volta a ler, para trazer também o nome do turno
        return buscarPorUsername(username)
                .orElseThrow(() -> new ErroHttp(500, "Não foi possível ler o utilizador criado."));
    }

    @Override
    public void atribuirTurno(long coordenadorId, Long turnoId) {
        try (Connection conexao = ConexaoBD.obterConexao()) {
            conexao.setAutoCommit(false);

            try {
                // Liberta o turno actual (se tiver) e ocupa o novo, tudo na mesma transacção.
                // Se o novo estiver ocupado, o rollback devolve o coordenador ao turno antigo.
                try (PreparedStatement libertar = conexao.prepareStatement(
                        "UPDATE turno SET coordenador_id = NULL WHERE coordenador_id = ?")) {
                    libertar.setLong(1, coordenadorId);
                    libertar.executeUpdate();
                }

                if (turnoId != null) {
                    associarTurno(conexao, coordenadorId, turnoId);
                }

                conexao.commit();

            } catch (SQLException | RuntimeException e) {
                conexao.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw converterErro(e);
        }
    }

    @Override
    public void alterarSenha(long utilizadorId, String novoHash) {
        String sql = "UPDATE utilizador SET hash_palavra_passe = ?, deve_alterar_senha = 0 "
                + "WHERE id = ?";

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, novoHash);
            comando.setLong(2, utilizadorId);
            comando.executeUpdate();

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

    /** Põe o coordenador no turno, se o turno existir e ainda não tiver coordenador. */
    private void associarTurno(Connection conexao, long utilizadorId, long turnoId)
            throws SQLException {
        String sql = "UPDATE turno SET coordenador_id = ? WHERE id = ? AND coordenador_id IS NULL";

        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setLong(1, utilizadorId);
            comando.setLong(2, turnoId);
            if (comando.executeUpdate() == 1) {
                return;
            }
        }

        // Nenhuma linha mudou: o turno não existe, ou já tem coordenador
        try (PreparedStatement existe = conexao.prepareStatement(
                "SELECT 1 FROM turno WHERE id = ?")) {
            existe.setLong(1, turnoId);
            try (ResultSet resultado = existe.executeQuery()) {
                if (resultado.next()) {
                    throw new ValidacaoException("turno_id",
                            "Esse turno já tem coordenador. Escolha outro turno.");
                }
            }
        }
        throw new ValidacaoException("turno_id",
                "O turno escolhido não existe. Escolha outro turno.");
    }

    private List<Utilizador> consultar(String complemento, Object... parametros) {
        String sql = SELECT + complemento;

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            for (int i = 0; i < parametros.length; i++) {
                comando.setObject(i + 1, parametros[i]);
            }

            try (ResultSet resultado = comando.executeQuery()) {
                List<Utilizador> utilizadores = new ArrayList<>();
                while (resultado.next()) {
                    utilizadores.add(mapear(resultado));
                }
                return utilizadores;
            }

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
                r.getString("turno_nome"),
                r.getInt("deve_alterar_senha") == 1);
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