package ao.isptec.caderneta.dao;

import ao.isptec.caderneta.database.ConexaoBD;
import ao.isptec.caderneta.exception.NaoEncontradoException;
import ao.isptec.caderneta.exception.ValidacaoException;
import ao.isptec.caderneta.model.Aluno;
import ao.isptec.caderneta.util.ErroHttp;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AlunoDaoSQLite implements AlunoDao {

    private static final String CAMPOS =
            "SELECT a.id, a.numero_processo, a.nome, " +
            "a.data_nascimento, a.sexo, a.contacto, " +
            "a.turma_id, a.activo FROM aluno a ";

    @Override
    public Aluno guardar(Aluno aluno) {

        String sql = """
                INSERT INTO aluno
                (numero_processo, nome, data_nascimento,
                 sexo, contacto, turma_id, activo)
                VALUES (?, ?, ?, ?, ?, ?, 1)
                """;

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando =
                     conexao.prepareStatement(sql,
                             java.sql.Statement.RETURN_GENERATED_KEYS)) {

            preencherParametros(comando, aluno);

            comando.executeUpdate();

            try (ResultSet resultado = comando.getGeneratedKeys()) {
                if (resultado.next()) {
                    return new Aluno(
                            resultado.getLong(1),
                            aluno.getNumeroProcesso(),
                            aluno.getNome(),
                            aluno.getDataNascimento(),
                            aluno.getSexo(),
                            aluno.getContacto(),
                            aluno.getTurmaId(),
                            true
                    );
                }
            }

            throw new ErroHttp(
                    500,
                    "Não foi possível obter o ID do aluno."
            );

        } catch (SQLException e) {
            throw converterErro(e);
        }
    }

    @Override
    public List<Aluno> listarTodos() {

        String sql = CAMPOS +
                "WHERE a.activo = 1 ORDER BY a.nome";

        List<Aluno> alunos = new ArrayList<>();

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {

            while (resultado.next()) {
                alunos.add(mapearAluno(resultado));
            }

            return alunos;

        } catch (SQLException e) {
            throw converterErro(e);
        }
    }

    @Override
    public List<Aluno> listarPorTurno(long turnoId) {

        String sql = CAMPOS +
                "INNER JOIN turma t ON t.id = a.turma_id " +
                "WHERE t.turno_id = ? AND a.activo = 1 " +
                "ORDER BY a.nome";

        List<Aluno> alunos = new ArrayList<>();

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setLong(1, turnoId);

            try (ResultSet resultado = comando.executeQuery()) {

                while (resultado.next()) {
                    alunos.add(mapearAluno(resultado));
                }
            }

            return alunos;

        } catch (SQLException e) {
            throw converterErro(e);
        }
    }

    @Override
    public Optional<Aluno> buscarPorId(long id) {

        String sql = CAMPOS +
                "WHERE a.id = ? AND a.activo = 1";

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setLong(1, id);

            try (ResultSet resultado = comando.executeQuery()) {

                if (resultado.next()) {
                    return Optional.of(mapearAluno(resultado));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw converterErro(e);
        }
    }

    @Override
    public Optional<Aluno> buscarPorNumeroProcesso(
            String numeroProcesso) {

        String sql = CAMPOS +
                "WHERE a.numero_processo = ?";

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, numeroProcesso);

            try (ResultSet resultado = comando.executeQuery()) {

                if (resultado.next()) {
                    return Optional.of(mapearAluno(resultado));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw converterErro(e);
        }
    }

    @Override
    public Aluno actualizar(long id, Aluno aluno) {

        String sql = """
                UPDATE aluno
                SET numero_processo = ?,
                    nome = ?,
                    data_nascimento = ?,
                    sexo = ?,
                    contacto = ?,
                    turma_id = ?
                WHERE id = ? AND activo = 1
                """;

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            preencherParametros(comando, aluno);
            comando.setLong(7, id);

            int linhas = comando.executeUpdate();

            if (linhas == 0) {
                throw new NaoEncontradoException(
                        "Aluno não encontrado ou desactivado."
                );
            }

            return new Aluno(
                    id,
                    aluno.getNumeroProcesso(),
                    aluno.getNome(),
                    aluno.getDataNascimento(),
                    aluno.getSexo(),
                    aluno.getContacto(),
                    aluno.getTurmaId(),
                    true
            );

        } catch (SQLException e) {
            throw converterErro(e);
        }
    }

    @Override
    public void desactivar(long id) {

        String sql =
                "UPDATE aluno SET activo = 0 WHERE id = ? AND activo = 1";

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setLong(1, id);

            int linhas = comando.executeUpdate();

            if (linhas == 0) {
                throw new NaoEncontradoException(
                        "Aluno não encontrado ou já desactivado."
                );
            }

        } catch (SQLException e) {
            throw converterErro(e);
        }
    }

    @Override
public List<Aluno> listarPorTurma(long turmaId) {

    String sql = CAMPOS +
            "WHERE a.turma_id = ? AND a.activo = 1 " +
            "ORDER BY a.nome";

    List<Aluno> alunos = new ArrayList<>();

    try (Connection conexao = ConexaoBD.obterConexao();
         PreparedStatement comando = conexao.prepareStatement(sql)) {

        comando.setLong(1, turmaId);

        try (ResultSet resultado = comando.executeQuery()) {

            while (resultado.next()) {
                alunos.add(mapearAluno(resultado));
            }
        }

        return alunos;

    } catch (SQLException e) {
        throw converterErro(e);
    }
}

@Override
public void actualizarTurma(long alunoId, Long turmaId) {

    String sql =
            "UPDATE aluno SET turma_id = ? " +
            "WHERE id = ? AND activo = 1";

    try (Connection conexao = ConexaoBD.obterConexao();
         PreparedStatement comando = conexao.prepareStatement(sql)) {

        comando.setObject(1, turmaId);
        comando.setLong(2, alunoId);

        int linhas = comando.executeUpdate();

        if (linhas == 0) {
            throw new NaoEncontradoException(
                    "Aluno não encontrado ou desactivado."
            );
        }

    } catch (SQLException e) {
        throw converterErro(e);
    }
}

    private void preencherParametros(
            PreparedStatement comando, Aluno aluno) throws SQLException {

        comando.setString(1, aluno.getNumeroProcesso());
        comando.setString(2, aluno.getNome());
        comando.setString(3, aluno.getDataNascimento().toString());
        comando.setString(4, aluno.getSexo());
        comando.setString(5, aluno.getContacto());
        comando.setObject(6, aluno.getTurmaId());    }

    private Aluno mapearAluno(ResultSet resultado) throws SQLException {

        return new Aluno(
                resultado.getLong("id"),
                resultado.getString("numero_processo"),
                resultado.getString("nome"),
                LocalDate.parse(resultado.getString("data_nascimento")),
                resultado.getString("sexo"),
                resultado.getString("contacto"),
                resultado.getObject("turma_id", Long.class),
                resultado.getInt("activo") == 1
        );
    }

    private RuntimeException converterErro(SQLException e) {

        String mensagem = e.getMessage() == null
                ? ""
                : e.getMessage().toLowerCase();

        if (mensagem.contains("unique constraint")) {
            return new ValidacaoException(
                    "numeroProcesso",
                    "Já existe um aluno com este número de processo."
            );
        }

        if (mensagem.contains("foreign key constraint")) {
            return new ValidacaoException(
                    "turmaId",
                    "A turma seleccionada não existe."
            );
        }

        return new ErroHttp(
                500,
                "Erro ao aceder à base de dados."
        );
    }
}
