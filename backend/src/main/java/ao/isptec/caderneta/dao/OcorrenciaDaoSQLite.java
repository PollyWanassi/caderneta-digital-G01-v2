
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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class OcorrenciaDaoSQLite implements OcorrenciaDao {

    private static final Logger LOGGER =
            Logger.getLogger(OcorrenciaDaoSQLite.class.getName());

    @Override
    public List<Ocorrencia> listar(
            long turnoId,
            Long alunoId,
            Long turmaId,
            LocalDate data) {

        return consultar(turnoId, alunoId, turmaId, data, null);
    }

    @Override
    public Optional<Ocorrencia> buscarPorId(long id, long turnoId) {

        List<Ocorrencia> ocorrencias =
                consultar(turnoId, null, null, null, id);

        return ocorrencias.stream().findFirst();
    }

    private List<Ocorrencia> consultar(
            long turnoId,
            Long alunoId,
            Long turmaId,
            LocalDate data,
            Long ocorrenciaId) {

        StringBuilder sql = new StringBuilder("""
                SELECT
                    o.id,
                    o.data_hora,
                    o.local,
                    o.tipo,
                    o.gravidade,
                    o.descricao,
                    o.registada_por,
                    oa.aluno_id,
                    oa.papel
                FROM ocorrencia o
                INNER JOIN utilizador u
                    ON u.id = o.registada_por
                INNER JOIN turno tu
                    ON tu.coordenador_id = u.id
                LEFT JOIN ocorrencia_aluno oa
                    ON oa.ocorrencia_id = o.id
                WHERE tu.id = ?
                """);

        if (alunoId != null) {
            sql.append("""
                    AND EXISTS (
                        SELECT 1
                        FROM ocorrencia_aluno oa2
                        WHERE oa2.ocorrencia_id = o.id
                        AND oa2.aluno_id = ?
                    )
                    """);
        }

        if (turmaId != null) {
            sql.append("""
                    AND EXISTS (
                        SELECT 1
                        FROM ocorrencia_aluno oa2
                        INNER JOIN aluno a2
                            ON a2.id = oa2.aluno_id
                        WHERE oa2.ocorrencia_id = o.id
                        AND a2.turma_id = ?
                    )
                    """);
        }

        if (data != null) {
            sql.append(" AND date(o.data_hora) = ?");
        }

        if (ocorrenciaId != null) {
            sql.append(" AND o.id = ?");
        }

        sql.append(" ORDER BY o.data_hora DESC, o.id DESC, oa.aluno_id");

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando =
                     conexao.prepareStatement(sql.toString())) {

            int parametro = 1;

            comando.setLong(parametro++, turnoId);

            if (alunoId != null) {
                comando.setLong(parametro++, alunoId);
            }

            if (turmaId != null) {
                comando.setLong(parametro++, turmaId);
            }

            if (data != null) {
                comando.setString(parametro++, data.toString());
            }

            if (ocorrenciaId != null) {
                comando.setLong(parametro, ocorrenciaId);
            }

            Map<Long, Ocorrencia> ocorrencias = new LinkedHashMap<>();
            Map<Long, List<AlunoEnvolvido>> alunosPorOcorrencia =
                    new LinkedHashMap<>();

            try (ResultSet r = comando.executeQuery()) {

                while (r.next()) {

                    long id = r.getLong("id");

                    if (!ocorrencias.containsKey(id)) {

                        Ocorrencia ocorrencia = new Ocorrencia(
                                id,
                                LocalDateTime.parse(r.getString("data_hora")),
                                r.getString("local"),
                                TipoOcorrencia.valueOf(r.getString("tipo")),
                                Gravidade.valueOf(r.getString("gravidade")),
                                r.getString("descricao"),
                                r.getLong("registada_por"),
                                new ArrayList<>()
                        );

                        ocorrencias.put(id, ocorrencia);
                        alunosPorOcorrencia.put(id, new ArrayList<>());
                    }

                    long alunoEnvolvidoId = r.getLong("aluno_id");

                    if (!r.wasNull()) {
                        alunosPorOcorrencia.get(id).add(
                                new AlunoEnvolvido(
                                        alunoEnvolvidoId,
                                        PapelAluno.valueOf(r.getString("papel"))
                                )
                        );
                    }
                }
            }

            List<Ocorrencia> resultado = new ArrayList<>();

            for (Ocorrencia ocorrencia : ocorrencias.values()) {
                resultado.add(new Ocorrencia(
                        ocorrencia.id(),
                        ocorrencia.dataHora(),
                        ocorrencia.local(),
                        ocorrencia.tipo(),
                        ocorrencia.gravidade(),
                        ocorrencia.descricao(),
                        ocorrencia.registadaPor(),
                        alunosPorOcorrencia.get(ocorrencia.id())
                ));
            }

            return resultado;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE,
                    "Falha ao consultar ocorrências.", e);
            throw new ErroHttp(
                    500, "Erro ao aceder à base de dados.");
        }
    }

    @Override
    public List<OcorrenciaDoAluno> listarPorAluno(
            long alunoId,
            long turnoId) {

        String sql = """
                SELECT
                    o.id,
                    o.data_hora,
                    o.local,
                    o.tipo,
                    o.gravidade,
                    o.descricao,
                    oa.papel
                FROM ocorrencia o
                INNER JOIN utilizador u
                    ON u.id = o.registada_por
                INNER JOIN turno tu
                    ON tu.coordenador_id = u.id
                INNER JOIN ocorrencia_aluno oa
                    ON oa.ocorrencia_id = o.id
                WHERE oa.aluno_id = ?
                AND tu.id = ?
                ORDER BY o.data_hora DESC, o.id DESC
                """;

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setLong(1, alunoId);
            comando.setLong(2, turnoId);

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
                            PapelAluno.valueOf(r.getString("papel"))
                    ));
                }
            }

            return historico;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE,
                    "Falha ao ler o histórico.", e);
            throw new ErroHttp(
                    500, "Erro ao aceder à base de dados.");
        }
    }

    @Override
    public boolean actualizar(Ocorrencia o, long turnoId) {

        String sql = """
                UPDATE ocorrencia
                SET data_hora = ?,
                    local = ?,
                    tipo = ?,
                    gravidade = ?,
                    descricao = ?
                WHERE id = ?
                AND EXISTS (
                    SELECT 1
                    FROM turno tu
                    WHERE tu.coordenador_id = ocorrencia.registada_por
                    AND tu.id = ?
                )
                """;

        try (Connection conexao = ConexaoBD.obterConexao()) {

            conexao.setAutoCommit(false);

            try {
                int linhas;

                try (PreparedStatement comando =
                        conexao.prepareStatement(sql)) {

                    comando.setString(1, o.dataHora().toString());
                    comando.setString(2, o.local());
                    comando.setString(3, o.tipo().name());
                    comando.setString(4, o.gravidade().name());
                    comando.setString(5, o.descricao());
                    comando.setLong(6, o.id());
                    comando.setLong(7, turnoId);

                    linhas = comando.executeUpdate();
                }

                if (linhas == 0) {
                    conexao.rollback();
                    return false;
                }

                try (PreparedStatement comando =
                        conexao.prepareStatement("""
                            DELETE FROM ocorrencia_aluno
                            WHERE ocorrencia_id = ?
                            """)) {

                    comando.setLong(1, o.id());
                    comando.executeUpdate();
                }

                try (PreparedStatement comando =
                        conexao.prepareStatement("""
                            INSERT INTO ocorrencia_aluno
                            (ocorrencia_id, aluno_id, papel)
                            VALUES (?, ?, ?)
                            """)) {

                    for (AlunoEnvolvido aluno : o.alunos()) {
                        comando.setLong(1, o.id());
                        comando.setLong(2, aluno.alunoId());
                        comando.setString(3, aluno.papel().name());
                        comando.executeUpdate();
                    }
                }

                conexao.commit();
                return true;

            } catch (SQLException e) {
                conexao.rollback();
                throw e;
            }

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE,
                    "Falha ao actualizar a ocorrência.", e);

            throw new ErroHttp(
                    500, "Erro ao actualizar a ocorrência.");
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
                        throw new ErroHttp(
                                500, "Não foi possível registar a ocorrência.");
                    }
                    id = chaves.getLong(1);
                }
            }

            try (PreparedStatement comando = conexao.prepareStatement(
                    """
                    INSERT INTO ocorrencia_aluno
                    (ocorrencia_id, aluno_id, papel)
                    VALUES (?, ?, ?)
                    """)) {

                for (AlunoEnvolvido aluno : o.alunos()) {
                    comando.setLong(1, id);
                    comando.setLong(2, aluno.alunoId());
                    comando.setString(3, aluno.papel().name());
                    comando.executeUpdate();
                }
            }

            conexao.commit();

            return new Ocorrencia(
                    id,
                    o.dataHora(),
                    o.local(),
                    o.tipo(),
                    o.gravidade(),
                    o.descricao(),
                    o.registadaPor(),
                    o.alunos()
            );

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE,
                    "Falha ao guardar a ocorrência.", e);
            throw new ErroHttp(
                    500, "Erro ao aceder à base de dados.");
        }
    }
}
