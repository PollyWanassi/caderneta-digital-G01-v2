
const API_URL = "/api";

// Erro específico da API
class ErroApi extends Error {
    constructor(status, mensagem, campo = null) {
        super(mensagem);
        this.name = "ErroApi";
        this.status = status;
        this.campo = campo;
    }
}

// Função central para realizar pedidos
async function fazerPedido(endpoint, metodo = "GET", dados = null) {
    const opcoes = {
        method: metodo,
        headers: {},
        credentials: "same-origin"
    };

    if (dados instanceof URLSearchParams) {
        // Formato usado pelo formulário de login
        opcoes.headers["Content-Type"] =
            "application/x-www-form-urlencoded";
        opcoes.body = dados.toString();

    } else if (dados !== null) {
        // Formato usado pelos restantes pedidos
        opcoes.headers["Content-Type"] = "application/json";
        opcoes.body = JSON.stringify(dados);
    }

    let resposta;

    try {
        resposta = await fetch(`${API_URL}${endpoint}`, opcoes);
    } catch (erro) {
               throw new ErroApi(0, "Não foi possível contactar o servidor. Verifique a ligação e tente novamente.");
    }

    if (resposta.status === 204) {
        return null;
    }

    let resultado = null;

    const tipo = resposta.headers.get("content-type") || "";

    if (tipo.includes("application/json")) {
        resultado = await resposta.json();
    }

    if (!resposta.ok) {
        let mensagem;

        if (resposta.status === 401) {
            mensagem = resultado?.erro || "Sessão inválida ou não iniciada.";
        } else if (resposta.status === 403) {
            mensagem = resultado?.erro || "Não tem permissão para realizar esta operação.";
        } else {
            mensagem = resultado?.erro || `Ocorreu um erro (${resposta.status}).`;
        }

        const erro = new ErroApi(resposta.status, mensagem);
        erro.campo = resultado?.campo;
        throw erro;
    }

    return resultado;
}

// Consultar dados (GET)
async function consultar(endpoint) {
    return fazerPedido(endpoint, "GET");
}

// Cadastrar dados (POST)
async function cadastrar(endpoint, dados) {
    return fazerPedido(endpoint, "POST", dados);
}

// Actualizar dados (PUT)
async function actualizar(endpoint, dados) {
    return fazerPedido(endpoint, "PUT", dados);
}

// Eliminar dados (DELETE)
async function eliminar(endpoint) {
    return fazerPedido(endpoint, "DELETE");
}
