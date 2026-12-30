package ao.isptec.caderneta.dao;

import ao.isptec.caderneta.database.ConexaoBD;
import ao.isptec.caderneta.model.AlunoEnvolvido;
import ao.isptec.caderneta.model.Gravidade;
import ao.isptec.caderneta.model.Ocorrencia;
import ao.isptec.caderneta.model.OcorrenciaDoAluno;
import ao.isptec.caderneta.model.PapelAluno;
import ao.isptec.caderneta.model.TipoOcorrencia;
import ao.isptec.caderneta.util.ErroHttp;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class OcorrenciaDaoSQLite implements OcorrenciaDao {

    private static final Logger LOGGER =
            Logger.getLogger(OcorrenciaDaoSQLite.class.getName());

    @Override
    public List<OcorrenciaDoAluno> listarPorAluno(long alunoId) {

        String sql = """
                SELECT o.id, o.data_hora, o.local, o.tipo, o.gravidade,
                       o.descricao, oa.papel
                FROM ocorrencia o
                INNER JOIN ocorrencia_aluno oa ON oa.ocorrencia_id = o.id
                WHERE oa.aluno_id = ?
                ORDER BY o.data_hora DESC, o.id DESC
                """;

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setLong(1, alunoId);
            List<OcorrenciaDoAluno> historico = new ArrayList<>();

            try (ResultSet r = comando.executeQuery()) {
                while (r.next()) {
                    historico.add(new OcorrenciaDoAluno(
                            r.getLong("id"),
                            r.getString("data_hora"),
                            r.getString("local"),
                            TipoOcorrencia.valueOf(r.getString("tipo")),
                            Gravidade.valueOf(r.getString("gravidade")),
                            r.getString("descricao"),
                            PapelAluno.valueOf(r.getString("papel"))));
                }
            }
            return historico;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Falha ao ler o histórico.", e);
            throw new ErroHttp(500, "Erro ao aceder à base de dados.");
        }
    }

    @Override
    public Ocorrencia guardar(Ocorrencia o) {

        String sql = """
                INSERT INTO ocorrencia
                (data_hora, local, tipo, gravidade, descricao, registada_por)
                VALUES (?, ?, ?, ?, ?, ?)
                RETURNING id
                """;

        // Ocorrência e alunos são gravados juntos: ou tudo ou nada.
        // Se algo falhar antes do commit, o fecho da ligação anula tudo.
        try (Connection conexao = ConexaoBD.obterConexao()) {

            conexao.setAutoCommit(false);
            long id;

            try (PreparedStatement comando = conexao.prepareStatement(sql)) {
                comando.setString(1, o.dataHora().toString());
                comando.setString(2, o.local());
                comando.setString(3, o.tipo().name());
                comando.setString(4, o.gravidade().name());
                comando.setString(5, o.descricao());
                comando.setLong(6, o.registadaPor());

                try (ResultSet chaves = comando.executeQuery()) {
                    if (!chaves.next()) {
                        throw new ErroHttp(500, "Não foi possível registar a ocorrência.");
                    }
                    id = chaves.getLong(1);
                }
            }

            try (PreparedStatement comando = conexao.prepareStatement(
                    "INSERT INTO ocorrencia_aluno (ocorrencia_id, aluno_id, papel) "
                            + "VALUES (?, ?, ?)")) {
                for (AlunoEnvolvido aluno : o.alunos()) {
                    comando.setLong(1, id);
                    comando.setLong(2, aluno.alunoId());
                    comando.setString(3, aluno.papel().name());
                    comando.executeUpdate();
                }
            }

            conexao.commit();

            return new Ocorrencia(id, o.dataHora(), o.local(), o.tipo(),
                    o.gravidade(), o.descricao(), o.registadaPor(), o.alunos());

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Falha ao guardar a ocorrência.", e);
            throw new ErroHttp(500, "Erro ao aceder à base de dados.");
        }
    }
}
