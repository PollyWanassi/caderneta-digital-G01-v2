package ao.isptec.caderneta.service;

import ao.isptec.caderneta.dao.UtilizadorDao;
import ao.isptec.caderneta.exception.NaoEncontradoException;
import ao.isptec.caderneta.exception.ValidacaoException;
import ao.isptec.caderneta.model.Perfil;
import ao.isptec.caderneta.model.Utilizador;
import ao.isptec.caderneta.security.HashSenha;
import ao.isptec.caderneta.util.ErroHttp;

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

    public List<Utilizador> listarCoordenadores() {
        return dao.listarPorPerfil(Perfil.COORDENADOR);
    }

    /** Registo genérico (página de utilizadores). O coordenador tem de ter turno. */
    public Utilizador registar(String nome, String username, String senha,
                               String perfilTexto, String turnoTexto) {
        // A ordem segue a do formulário: o primeiro erro é o do primeiro campo
        String nomeLimpo = validarNome(nome);
        String usernameLimpo = validarUsername(username);
        validarSenha(senha, "senha");
        Perfil perfil = lerPerfil(perfilTexto);
        Long turnoId = perfil == Perfil.COORDENADOR ? lerTurnoObrigatorio(turnoTexto) : null;

        // Conta criada pelo director: a palavra-passe é temporária
        return dao.guardar(nomeLimpo, usernameLimpo, HashSenha.gerar(senha),
                perfil, turnoId, true);
    }

    /** Conta de coordenador criada pelo director: palavra-passe temporária, turno opcional. */
    public Utilizador registarCoordenador(String nome, String username,
                                          String senhaTemporaria, String turnoTexto) {
        String nomeLimpo = validarNome(nome);
        String usernameLimpo = validarUsername(username);
        validarSenha(senhaTemporaria, "senha");
        Long turnoId = lerTurnoOpcional(turnoTexto);

        return dao.guardar(nomeLimpo, usernameLimpo, HashSenha.gerar(senhaTemporaria),
                Perfil.COORDENADOR, turnoId, true);
    }

    /** Atribui, muda ou retira (texto vazio) o turno de um coordenador. */
    public Utilizador atribuirTurno(long coordenadorId, String turnoTexto) {
        dao.buscarPorId(coordenadorId)
                .filter(u -> u.getPerfil() == Perfil.COORDENADOR)
                .orElseThrow(() -> new NaoEncontradoException("Coordenador não encontrado."));

        dao.atribuirTurno(coordenadorId, lerTurnoOpcional(turnoTexto));

        return dao.buscarPorId(coordenadorId)
                .orElseThrow(() -> new NaoEncontradoException("Coordenador não encontrado."));
    }

    /** O dono da conta troca a palavra-passe (obrigatório no primeiro acesso). */
    public void alterarSenha(String username, String senhaActual,
                             String novaSenha, String confirmacao) {
        Utilizador utilizador = dao.buscarPorUsername(username)
                .orElseThrow(() -> new ErroHttp(401, "Sessão inválida ou expirada. Inicie sessão."));

        if (senhaActual == null || senhaActual.isEmpty()) {
            throw new ValidacaoException("senha_actual", "Escreva a palavra-passe actual.");
        }
        if (!HashSenha.verificar(senhaActual, utilizador.getHashPalavraPasse())) {
            throw new ValidacaoException("senha_actual", "A palavra-passe actual está incorrecta.");
        }

        validarSenha(novaSenha, "nova_senha");

        if (!novaSenha.equals(confirmacao)) {
            throw new ValidacaoException("confirmacao",
                    "A confirmação não coincide com a nova palavra-passe.");
        }
        if (HashSenha.verificar(novaSenha, utilizador.getHashPalavraPasse())) {
            throw new ValidacaoException("nova_senha",
                    "A nova palavra-passe tem de ser diferente da actual.");
        }

        dao.alterarSenha(utilizador.getId(), HashSenha.gerar(novaSenha));
    }

    /**
     * Se a tabela estiver vazia, cria um director e um coordenador de teste.
     * Dados fictícios (Lei n.º 22/11). Não exigem troca de palavra-passe, para as demonstrações.
     */
    public void criarContasDeTeste() {
        if (dao.contar() > 0) {
            return;
        }
        dao.guardar("Director Teste", "director", HashSenha.gerar("Director#2026"),
                Perfil.DIRECTOR, null, false);
        dao.guardar("Coordenador Teste", "coordenador", HashSenha.gerar("Coord#2026"),
                Perfil.COORDENADOR, null, false);
        System.out.println("Contas de teste criadas (dados fictícios).");
    }

    private static String validarNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new ValidacaoException("nome", "O nome é obrigatório.");
        }
        String limpo = nome.trim();
        if (limpo.length() > 100) {
            throw new ValidacaoException("nome", "O nome não pode ter mais de 100 caracteres.");
        }
        return limpo;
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

    private static void validarSenha(String senha, String campo) {
        if (senha == null || senha.isEmpty()) {
            throw new ValidacaoException(campo, "A palavra-passe é obrigatória.");
        }
        if (senha.length() < 8) {
            throw new ValidacaoException(campo, "A palavra-passe deve ter pelo menos 8 caracteres.");
        }
        if (senha.length() > 72) {
            throw new ValidacaoException(campo, "A palavra-passe não pode ter mais de 72 caracteres.");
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

    private static Long lerTurnoObrigatorio(String texto) {
        Long turnoId = lerTurnoOpcional(texto);
        if (turnoId == null) {
            throw new ValidacaoException("turno_id", "Escolha o turno do coordenador.");
        }
        return turnoId;
    }

    /** Texto vazio = sem turno. */
    private static Long lerTurnoOpcional(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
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
}