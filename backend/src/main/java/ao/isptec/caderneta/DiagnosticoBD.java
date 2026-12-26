package ao.isptec.caderneta;

import ao.isptec.caderneta.database.ConexaoBD;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;

public class DiagnosticoBD {

    public static void main(String[] args) {

        String[] tabelas = {"turno", "curso", "classe", "turma"};

        try (Connection conexao = ConexaoBD.obterConexao()) {

            for (String tabela : tabelas) {

                System.out.println("\n================================");
                System.out.println("TABELA: " + tabela);
                System.out.println("================================");

                try (Statement comando = conexao.createStatement();
                     ResultSet colunas = comando.executeQuery(
                         "PRAGMA table_info(" + tabela + ")")) {

                    System.out.println("\nCOLUNAS:");

                    while (colunas.next()) {
                        System.out.println(
                            colunas.getString("name") +
                            " | Tipo: " +
                            colunas.getString("type") +
                            " | Obrigatório: " +
                            colunas.getInt("notnull")
                        );
                    }
                }

                try (Statement comando = conexao.createStatement();
                     ResultSet dados = comando.executeQuery(
                         "SELECT * FROM " + tabela)) {

                    ResultSetMetaData meta = dados.getMetaData();
                    int quantidade = meta.getColumnCount();

                    System.out.println("\nREGISTOS:");

                    for (int i = 1; i <= quantidade; i++) {
                        System.out.print(meta.getColumnName(i) + "\t");
                    }

                    System.out.println();

                    int total = 0;

                    while (dados.next()) {
                        for (int i = 1; i <= quantidade; i++) {
                            System.out.print(
                                dados.getString(i) + "\t");
                        }

                        System.out.println();
                        total++;
                    }

                    System.out.println("Total de registos: " + total);
                }
            }

        } catch (Exception e) {
            System.out.println("Erro no diagnóstico: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
