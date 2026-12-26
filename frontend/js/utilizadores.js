const ENDPOINT_UTILIZADORES = "/utilizadores";
const CAMPOS = ["nome", "username", "senha", "perfil"];
const ROTULO_PERFIL = { DIRECTOR: "Director", COORDENADOR: "Coordenador" };

const formulario = document.getElementById("formUtilizador");
const areaFormulario = document.getElementById("areaFormulario");
const botaoNovo = document.getElementById("novoUtilizador");
const mensagem = document.getElementById("mensagem");

// MENSAGENS GERAIS
function mostrarMensagem(texto, tipo = "danger") {
    mensagem.textContent = texto;
    mensagem.className = `alert alert-${tipo} mb-3`;
}

function limparMensagem() {
    mensagem.textContent = "";
    mensagem.className = "mb-3";
}

// ERROS JUNTO AO CAMPO
function limparErros() {
    CAMPOS.forEach((campo) => {
        const entrada = document.getElementById(campo);
        entrada.classList.remove("is-invalid");
        entrada.removeAttribute("aria-invalid");
        document.getElementById(`erro-${campo}`).textContent = "";
    });
}

function mostrarErroCampo(campo, texto) {
    const entrada = document.getElementById(campo);
    entrada.classList.add("is-invalid");
    entrada.setAttribute("aria-invalid", "true");
    document.getElementById(`erro-${campo}`).textContent = texto;
}

// Validação no navegador: poupa um pedido ao servidor.
// A validação que conta é a do servidor, que repete estas regras.
function validarFormulario() {
    const erros = {};

    const nome = formulario.nome.value.trim();
    if (!nome) {
        erros.nome = "Escreva o nome completo do utilizador.";
    } else if (nome.length > 100) {
        erros.nome = "O nome não pode ter mais de 100 caracteres. Encurte-o.";
    }

    const username = formulario.username.value.trim().toLowerCase();
    if (!username) {
        erros.username = "Escreva o nome de utilizador.";
    } else if (!/^[a-z0-9._-]{3,30}$/.test(username)) {
        erros.username =
            "Use de 3 a 30 caracteres: letras, números, ponto, hífen ou sublinhado.";
    }

    const senha = formulario.senha.value;
    if (!senha) {
        erros.senha = "Escreva uma palavra-passe.";
    } else if (senha.length < 8) {
        erros.senha =
            "A palavra-passe deve ter pelo menos 8 caracteres. Acrescente mais caracteres.";
    } else if (senha.length > 72) {
        erros.senha = "A palavra-passe não pode ter mais de 72 caracteres.";
    }

    if (!formulario.perfil.value) {
        erros.perfil = "Escolha o perfil do utilizador.";
    }

    return erros;
}

// FORMULÁRIO
function mostrarFormulario() {
    limparMensagem();
    limparErros();
    formulario.reset();
    areaFormulario.hidden = false;
    document.getElementById("nome").focus();
}

function esconderFormulario() {
    areaFormulario.hidden = true;
    limparErros();
    formulario.reset();
}

// LISTAR UTILIZADORES
async function listarUtilizadores() {
    try {
        const utilizadores = await consultar(ENDPOINT_UTILIZADORES);

        // A tabela do D recebe texto: perfil e estado são convertidos aqui
        const linhas = utilizadores.map((u) => ({
            nome: u.nome,
            username: u.username,
            perfil: ROTULO_PERFIL[u.perfil] || u.perfil,
            estado: u.activo ? "Activo" : "Desactivado"
        }));

        criarTabela({
            contentor: document.getElementById("tabelaUtilizadores"),
            titulo: "Utilizadores registados",
            colunas: [
                { chave: "nome", rotulo: "Nome" },
                { chave: "username", rotulo: "Nome de utilizador" },
                { chave: "perfil", rotulo: "Perfil" },
                { chave: "estado", rotulo: "Estado" }
            ],
            linhas: linhas,
            filtros: ["perfil", "estado"]
        });

    } catch (erro) {
        tratarErroGeral(erro);
    }
}

function tratarErroGeral(erro) {
    if (erro.status === 401) {
        window.location.href = "/Login.html";
        return;
    }
    if (erro.status === 403) {
        botaoNovo.disabled = true;
        areaFormulario.hidden = true;
        document.getElementById("tabelaUtilizadores").textContent = "";
    }
    mostrarMensagem(erro.message);
}

// REGISTAR UTILIZADOR
formulario.addEventListener("submit", async (evento) => {
    evento.preventDefault();
    limparMensagem();
    limparErros();

    const erros = validarFormulario();
    const camposComErro = CAMPOS.filter((campo) => erros[campo]);

    if (camposComErro.length > 0) {
        camposComErro.forEach((campo) => mostrarErroCampo(campo, erros[campo]));
        document.getElementById(camposComErro[0]).focus();
        return;
    }

    const dados = new URLSearchParams();
    dados.append("nome", formulario.nome.value.trim());
    dados.append("username", formulario.username.value.trim());
    dados.append("senha", formulario.senha.value);
    dados.append("perfil", formulario.perfil.value);

    try {
        await cadastrar(ENDPOINT_UTILIZADORES, dados);

        esconderFormulario();
        mostrarMensagem("Utilizador registado com sucesso.", "success");
        await listarUtilizadores();
        botaoNovo.focus();

    } catch (erro) {
        // O servidor indica o campo errado (por exemplo, nome de utilizador repetido)
        if (CAMPOS.includes(erro.campo)) {
            mostrarErroCampo(erro.campo, erro.message);
            document.getElementById(erro.campo).focus();
        } else {
            tratarErroGeral(erro);
        }
    }
});

// BOTÕES
botaoNovo.addEventListener("click", mostrarFormulario);
document.getElementById("cancelar").addEventListener("click", () => {
    esconderFormulario();
    botaoNovo.focus();
});

// Carregar página
listarUtilizadores();