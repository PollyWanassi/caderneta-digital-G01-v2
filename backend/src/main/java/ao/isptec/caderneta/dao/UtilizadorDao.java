package ao.isptec.caderneta.dao;

import ao.isptec.caderneta.model.Perfil;
import ao.isptec.caderneta.model.Utilizador;

import java.util.List;
import java.util.Optional;

public interface UtilizadorDao {

    List<Utilizador> listarTodos();

    Optional<Utilizador> buscarPorUsername(String username);

    Utilizador guardar(String nome, String username, String hashPalavraPasse, Perfil perfil);

    long contar();
}