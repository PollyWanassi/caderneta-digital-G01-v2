package ao.isptec.caderneta.dao;

import ao.isptec.caderneta.database.ConexaoBD;
import ao.isptec.caderneta.model.Ocorrencia;
import ao.isptec.caderneta.util.ErroHttp;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class OcorrenciaDaoSQLite implements OcorrenciaDao {

    private static final Logger LOGGER =
            Logger.getLogger(OcorrenciaDaoSQLite.class.getName());

    @Override
    public Ocorrencia guardar(Ocorrencia o) {

        String sql = """
                INSERT INTO ocorrencia
                (data_hora, local, tipo, gravidade, descricao, registada_por)
                VALUES (?, ?, ?, ?, ?, ?)
                RETURNING id
                """;

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, o.dataHora().toString());
            comando.setString(2, o.local());
            comando.setString(3, o.tipo().name());
            comando.setString(4, o.gravidade().name());
            comando.setString(5, o.descricao());
            comando.setLong(6, o.registadaPor());

            try (ResultSet chaves = comando.executeQuery()) {
                if (chaves.next()) {
                    return new Ocorrencia(chaves.getLong(1), o.dataHora(),
                            o.local(), o.tipo(), o.gravidade(),
                            o.descricao(), o.registadaPor());
                }
            }

            throw new ErroHttp(500, "Não foi possível registar a ocorrência.");

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Falha ao guardar a ocorrência.", e);
            throw new ErroHttp(500, "Erro ao aceder à base de dados.");
        }
    }
}
