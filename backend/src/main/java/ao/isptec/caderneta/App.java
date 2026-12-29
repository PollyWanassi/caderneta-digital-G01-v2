package ao.isptec.caderneta;

import ao.isptec.caderneta.controller.AuthController;
import ao.isptec.caderneta.dao.UtilizadorDaoMemoria;
import ao.isptec.caderneta.security.GestorSessoes;

import ao.isptec.caderneta.util.Http;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Map;

import ao.isptec.caderneta.controller.TurnoController;
import ao.isptec.caderneta.dao.TurnoDaoSQLite;
import ao.isptec.caderneta.service.TurnoService;
import ao.isptec.caderneta.database.ConexaoBD;
import java.sql.SQLException;

import ao.isptec.caderneta.controller.OcorrenciaController;
import ao.isptec.caderneta.dao.OcorrenciaDaoSQLite;
import ao.isptec.caderneta.service.OcorrenciaService;

import ao.isptec.caderneta.dao.AlunoDaoSQLite;
import ao.isptec.caderneta.service.AlunoService;
import ao.isptec.caderneta.controller.AlunoController;

/** Ponto de entrada: arranca o servidor HTTP do JDK e serve a pasta frontend/. */
public class App {

    private static final int PORTA = 7070;

    private static final Map<String, String> TIPOS = Map.of(
            "html", "text/html; charset=UTF-8",
            "css", "text/css; charset=UTF-8",
            "js", "text/javascript; charset=UTF-8",
            "json", "application/json; charset=UTF-8",
            "png", "image/png",
            "jpg", "image/jpeg",
            "svg", "image/svg+xml",
            "ico", "image/x-icon"
    );

    private static final String PAGINA_404 = """
            <!DOCTYPE html>
            <html lang="pt">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1">
                <title>Página não encontrada</title>
            </head>
            <body>
                <h1>Página não encontrada</h1>
                <p><a href="/">Voltar ao início</a></p>
            </body>
            </html>
            """;

    public static void main(String[] args) throws IOException, SQLException {

       // Inicializar a base de dados
        ConexaoBD.inicializarBanco();

        System.out.println("Base de dados inicializada com sucesso.");

        // Funciona quer se arranque na raiz do projecto, quer dentro de backend/
        Path pasta = Files.exists(Path.of("frontend"))
                ? Path.of("frontend")
                : Path.of("../frontend");
        Path raiz = pasta.toAbsolutePath().normalize();

        HttpServer servidor = HttpServer.create(new InetSocketAddress(PORTA), 0);

        // Rota de saúde: devolve JSON
        servidor.createContext("/api/saude", Http.seguro(troca -> {
            if (!Http.metodoPermitido(troca, "GET")) {
                return;
            }
            Http.json(troca, 200, "{\"estado\":\"ok\"}");
        }));

                // Login, logout e sessão (utilizadores em memória até haver a tabela)
       GestorSessoes sessoes = new GestorSessoes();

        // Autenticação
        // Copia os utilizadores de teste para a tabela, para a ocorrência
        // poder guardar quem a registou (chave estrangeira)
        UtilizadorDaoMemoria utilizadores = UtilizadorDaoMemoria.comDadosDeTeste();
        utilizadores.copiarParaBaseDeDados();

        new AuthController(
                utilizadores,
                sessoes
        ).registar(servidor);

        // Gestão de turnos
        TurnoService turnoService = new TurnoService(
                new TurnoDaoSQLite()
        );

        new TurnoController(turnoService, sessoes).registar(servidor);

	// Gestão de alunos
	AlunoService alunoService = new AlunoService(
        	new AlunoDaoSQLite()
	);

	new AlunoController(alunoService, sessoes).registar(servidor);

        // Registo de ocorrências
        new OcorrenciaController(
                new OcorrenciaService(new OcorrenciaDaoSQLite()),
                sessoes
        ).registar(servidor);

        // Tudo o resto: ficheiros do frontend ou 404
        servidor.createContext("/", Http.seguro(troca -> servirFicheiro(troca, raiz)));

        servidor.start();

        System.out.println("Servidor a correr em http://localhost:" + PORTA);
        System.out.println("A servir ficheiros de: " + raiz);
    }

    private static void servirFicheiro(HttpExchange troca, Path raiz) throws IOException {

        if (!Http.metodoPermitido(troca, "GET")) {
            return;
        }

        String caminho = troca.getRequestURI().getPath();

        // Rotas da API que não existem respondem em JSON
        if (caminho.startsWith("/api/")) {
            Http.erro(troca, 404, "Recurso não encontrado.");
            return;
        }

        if (caminho.equals("/")) {
            caminho = "/index.html";
        }

        Path ficheiro;
        try {
            ficheiro = raiz.resolve(caminho.substring(1)).normalize();
        } catch (InvalidPathException e) {
            naoEncontrado(troca);
            return;
        }

        // Impede sair da pasta frontend/ (por exemplo com ../)
        if (!ficheiro.startsWith(raiz) || !Files.isRegularFile(ficheiro)) {
            naoEncontrado(troca);
            return;
        }

        String nome = ficheiro.getFileName().toString();
        String extensao = nome.substring(nome.lastIndexOf('.') + 1).toLowerCase();
        String tipo = TIPOS.getOrDefault(extensao, "application/octet-stream");

        Http.enviarBytes(troca, 200, tipo, Files.readAllBytes(ficheiro));
    }

    private static void naoEncontrado(HttpExchange troca) throws IOException {
        Http.enviar(troca, 404, "text/html; charset=UTF-8", PAGINA_404);
    }
}