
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
                
                StringBuilder instrucao = new StringBuilder();
                boolean dentroTrigger = false;

                for (String linha : script.split("\\R")) {

                    String texto = linha.trim();

                    if (texto.isEmpty() || texto.startsWith("--")) {
                        continue;
                    }

                    if (texto.toUpperCase().startsWith("CREATE TRIGGER")) {
                        dentroTrigger = true;
                    }

                    instrucao.append(linha).append("\n");

                    if (dentroTrigger) {

                        if (texto.equalsIgnoreCase("END;")) {
                            comando.execute(instrucao.toString());
                            instrucao.setLength(0);
                            dentroTrigger = false;
                        }

                    } else if (texto.endsWith(";")) {

                        comando.execute(instrucao.toString());
                        instrucao.setLength(0);
                    }
                }

                if (!instrucao.toString().isBlank()) {
                    comando.execute(instrucao.toString());
                }

                conexao.commit();

            } catch (SQLException erro) {

                conexao.rollback();
                throw erro;
            }
        }
    }
}
