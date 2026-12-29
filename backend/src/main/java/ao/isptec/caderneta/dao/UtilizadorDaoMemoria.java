package ao.isptec.caderneta.dao;

import ao.isptec.caderneta.database.ConexaoBD;
import ao.isptec.caderneta.model.Perfil;
import ao.isptec.caderneta.model.Utilizador;
import ao.isptec.caderneta.security.HashSenha;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class UtilizadorDaoMemoria implements UtilizadorDao {

    private final Map<String, Utilizador> porUsername = new HashMap<>();

    /** Dados fictícios (Lei n.º 22/11). Só para desenvolvimento e demonstração. */
    public static UtilizadorDaoMemoria comDadosDeTeste() {
        UtilizadorDaoMemoria dao = new UtilizadorDaoMemoria();
        dao.guardar(new Utilizador(1, "Director Teste", "director",
                HashSenha.gerar("Director#2026"), Perfil.DIRECTOR));
        dao.guardar(new Utilizador(2, "Coordenador Teste", "coordenador",
                HashSenha.gerar("Coord#2026"), Perfil.COORDENADOR));
        return dao;
    }

    /** Temporário: até o login usar a tabela utilizador. */
    public void copiarParaBaseDeDados() throws SQLException {
        String sql = "INSERT OR IGNORE INTO utilizador "
                + "(id, nome, username, hash_palavra_passe, perfil) VALUES (?, ?, ?, ?, ?)";

        try (Connection conexao = ConexaoBD.obterConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            for (Utilizador u : porUsername.values()) {
                comando.setLong(1, u.getId());
                comando.setString(2, u.getNome());
                comando.setString(3, u.getUsername());
                comando.setString(4, u.getHashPalavraPasse());
                comando.setString(5, u.getPerfil().name());
                comando.executeUpdate();
            }
        }
    }

    public void guardar(Utilizador utilizador) {
        porUsername.put(utilizador.getUsername().toLowerCase(), utilizador);
    }

    @Override
    public Optional<Utilizador> buscarPorUsername(String username) {
        if (username == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(porUsername.get(username.trim().toLowerCase()));
    }
}
