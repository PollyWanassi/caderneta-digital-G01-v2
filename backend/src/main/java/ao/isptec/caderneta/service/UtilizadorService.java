package ao.isptec.caderneta.service;

import ao.isptec.caderneta.dao.UtilizadorDao;
import ao.isptec.caderneta.exception.ValidacaoException;
import ao.isptec.caderneta.model.Perfil;
import ao.isptec.caderneta.model.Utilizador;
import ao.isptec.caderneta.security.HashSenha;

import java.util.List;
import java.util.regex.Pattern;

public class UtilizadorService {

    private static final Pattern USERNAME = Pattern.compile("[a-z0-9._-]{3,30}");

    private final UtilizadorDao dao;

    public UtilizadorService(UtilizadorDao dao) {
        this.dao = dao;
    }

    public List<Utilizador> listarTodos() {
        return dao.listarTodos();
    }

        public Utilizador registar(String nome, String username, String senha,
                               String perfilTexto, String turnoTexto) {
        // A ordem segue a do formulário: o primeiro erro é o do primeiro campo
       if (nome == null || nome.isBlank()) {
            throw new ValidacaoException("nome", "O nome é obrigatório.");
        }

        String nomeLimpo = nome.trim();

        if (nomeLimpo.length() > 100) {
            throw new ValidacaoException("nome", "O nome não pode ter mais de 100 caracteres.");
        }
        String usernameLimpo = validarUsername(username);
        validarSenha(senha);
        Perfil perfil = lerPerfil(perfilTexto);
        Long turnoId = lerTurno(perfil, turnoTexto);

        return dao.guardar(nomeLimpo, usernameLimpo, HashSenha.gerar(senha), perfil, turnoId);
    }

    /**
     * Se a tabela estiver vazia, cria um director e um coordenador de teste.
     * Dados fictícios (Lei n.º 22/11). Ainda não há turnos nesta altura, por isso
     * este coordenador fica sem turno: para testar, o director regista os turnos
     * e os coordenadores de cada turno.
     */
    public void criarContasDeTeste() {
        if (dao.contar() > 0) {
            return;
        }
        dao.guardar("Director Teste", "director", HashSenha.gerar("Director#2026"),
                Perfil.DIRECTOR, null);
        dao.guardar("Coordenador Teste", "coordenador", HashSenha.gerar("Coord#2026"),
                Perfil.COORDENADOR, null);
        System.out.println("Contas de teste criadas (dados fictícios).");
    }

    /** O coordenador tem de ter um turno; o director não tem (ignora-se o que vier). */
    private static Long lerTurno(Perfil perfil, String texto) {
        if (perfil != Perfil.COORDENADOR) {
            return null;
        }
        if (texto == null || texto.isBlank()) {
            throw new ValidacaoException("turno_id", "Escolha o turno do coordenador.");
        }
        try {
            long id = Long.parseLong(texto.trim());
            if (id <= 0) {
                throw new NumberFormatException();
            }
            return id;
        } catch (NumberFormatException e) {
            throw new ValidacaoException("turno_id", "Escolha um turno válido.");
        }
    }

    private static String validarUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new ValidacaoException("username", "O nome de utilizador é obrigatório.");
        }
        String limpo = username.trim().toLowerCase();
        if (!USERNAME.matcher(limpo).matches()) {
            throw new ValidacaoException("username",
                    "Use de 3 a 30 caracteres: letras, números, ponto, hífen ou sublinhado.");
        }
        return limpo;
    }

    private static void validarSenha(String senha) {
        if (senha == null || senha.isEmpty()) {
            throw new ValidacaoException("senha", "A palavra-passe é obrigatória.");
        }
        if (senha.length() < 8) {
            throw new ValidacaoException("senha", "A palavra-passe deve ter pelo menos 8 caracteres.");
        }
        if (senha.length() > 72) {
            throw new ValidacaoException("senha", "A palavra-passe não pode ter mais de 72 caracteres.");
        }
    }

    private static Perfil lerPerfil(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new ValidacaoException("perfil", "O perfil é obrigatório.");
        }
        try {
            return Perfil.valueOf(texto.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ValidacaoException("perfil", "Escolha um perfil válido: DIRECTOR ou COORDENADOR.");
        }
    }
} 
