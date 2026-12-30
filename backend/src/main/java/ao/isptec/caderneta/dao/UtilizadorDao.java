package ao.isptec.caderneta.dao;

import ao.isptec.caderneta.model.Perfil;
import ao.isptec.caderneta.model.Utilizador;

import java.util.List;
import java.util.Optional;

public interface UtilizadorDao {

    List<Utilizador> listarTodos();

    List<Utilizador> listarPorPerfil(Perfil perfil);

    Optional<Utilizador> buscarPorId(long id);

    Optional<Utilizador> buscarPorUsername(String username);

    /** turnoId é nulo para o director ou para um coordenador ainda sem turno. */
    Utilizador guardar(String nome, String username, String hashPalavraPasse,
                       Perfil perfil, Long turnoId, boolean deveAlterarSenha);

    /** Muda o coordenador de turno (turnoId nulo = retira o turno). Tudo ou nada. */
    void atribuirTurno(long coordenadorId, Long turnoId);

    /** Guarda a palavra-passe nova e deixa de exigir a troca. */
    void alterarSenha(long utilizadorId, String novoHash);

    long contar();
}