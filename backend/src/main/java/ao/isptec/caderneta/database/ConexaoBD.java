
package ao.isptec.caderneta.database;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexaoBD {

    private static final String URL = "jdbc:sqlite:caderneta.db";

    private ConexaoBD() {
        // Impede a criação de objectos desta classe.
    }

    public static Connection obterConexao() throws SQLException {

        Connection conexao = DriverManager.getConnection(URL);

        try (Statement comando = conexao.createStatement()) {
            comando.execute("PRAGMA foreign_keys = ON");
        }

        return conexao;
    }

    public static void inicializarBanco() throws SQLException, IOException {

        String script;

        // Lê o schema.sql que está dentro dos recursos do projecto.
        try (InputStream recurso =
                ConexaoBD.class.getResourceAsStream("/schema.sql")) {

            if (recurso == null) {
                throw new IOException("Ficheiro schema.sql não encontrado.");
            }

            script = new String(
                    recurso.readAllBytes(),
                    StandardCharsets.UTF_8
            );
        }

        // Executa as instruções SQL numa transacção.
        try (Connection conexao = obterConexao()) {

            conexao.setAutoCommit(false);

            try (Statement comando = conexao.createStatement()) {

                String[] instrucoes = script.split(";");

                for (String instrucao : instrucoes) {

                    String sql = instrucao.trim();

                    if (!sql.isEmpty()) {
                        comando.execute(sql);
                    }
                }

                conexao.commit();

            } catch (SQLException erro) {

                conexao.rollback();
                throw erro;
            }
        }
    }
}
