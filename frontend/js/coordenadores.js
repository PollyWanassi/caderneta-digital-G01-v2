const ENDPOINT_COORDENADORES = "/coordenadores";
const ENDPOINT_TURNOS = "/turnos";
const CAMPOS = ["nome", "username", "senha", "turno_id"];

const formulario = document.getElementById("formCoordenador");
const areaFormulario = document.getElementById("areaFormulario");
const botaoNovo = document.getElementById("novoCoordenador");
const mensagem = document.getElementById("mensagem");
const campoTurno = document.getElementById("turno_id");

const formAtribuir = document.getElementById("formAtribuir");
const selCoordenador = document.getElementById("coordenadorAtribuir");
const selTurno = document.getElementById("turnoAtribuir");

let coordenadores = [];
let turnos = [];

// MENSAGENS GERAIS
function mostrarMensagem(texto, tipo = "danger") {
    mensagem.textContent = texto;
    mensagem.className = `alert alert-${tipo} mb-3`;
}

function limparMensagem() {
    mensagem.textContent = "";
    mensagem.className = "mb-3";
}

// ERROS JUNTO AO CAMPO (o aviso de cada campo tem o id "erro-" + id do campo)
function mostrarErro(entrada, texto) {
    entrada.classList.add("is-invalid");
    entrada.setAttribute("aria-invalid", "true");
    document.getElementById(`erro-${entrada.id}`).textContent = texto;
}

function limparErro(entrada) {
    entrada.classList.remove("is-invalid");
    entrada.removeAttribute("aria-invalid");
    document.getElementById(`erro-${entrada.id}`).textContent = "";
}

function limparErrosDoFormulario() {
    CAMPOS.forEach((campo) => limparErro(document.getElementById(campo)));
}

// PALAVRA-PASSE TEMPORÁRIA ALEATÓRIA (sem caracteres que se confundem: I l 1 O 0)
function gerarSenhaTemporaria(tamanho = 12) {
    const alfabeto = "ABCDEFGHJKMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789";
    const limite = 256 - (256 % alfabeto.length);   // evita enviesar a escolha
    let senha = "";

    while (senha.length < tamanho) {
        const bytes = new Uint8Array(tamanho);
        crypto.getRandomValues(bytes);

        for (const byte of bytes) {
            if (byte < limite && senha.length < tamanho) {
                senha += alfabeto[byte % alfabeto.length];
            }
        }
    }
    return senha;
}

// QUEM TEM CADA TURNO
function donoDoTurno(turnoId, excepto = null) {
    return coordenadores.find((c) => c.turnoId === turnoId && c.id !== excepto) || null;
}

function opcaoDeTurno(turno, exceptoCoordenador = null) {
    const dono = donoDoTurno(turno.id, exceptoCoordenador);
    const texto = dono ? `${turno.nome} (ocupado por ${dono.nome})` : turno.nome;
    const opcao = new Option(texto, turno.id);
    opcao.disabled = Boolean(dono);   // cada turno só tem um coordenador
    return opcao;
}

function preencherTurnosDoFormulario() {
    campoTurno.replaceChildren(new Option("Sem turno por agora", ""));
    turnos.forEach((turno) => campoTurno.append(opcaoDeTurno(turno)));
}

function preencherTurnosDaAtribuicao() {
    const idCoordenador = Number(selCoordenador.value) || null;
    const actual = coordenadores.find((c) => c.id === idCoordenador);

    selTurno.replaceChildren(new Option("Sem turno", ""));
    turnos.forEach((turno) => selTurno.append(opcaoDeTurno(turno, idCoordenador)));

    selTurno.value = actual && actual.turnoId ? String(actual.turnoId) : "";
}

function preencherAtribuicao() {
    const anterior = selCoordenador.value;

    selCoordenador.replaceChildren(new Option("Escolha um coordenador", ""));
    coordenadores.forEach((c) => {
        selCoordenador.append(new Option(`${c.nome} (${c.username})`, c.id));
    });

    selCoordenador.value = anterior;
    if (selCoordenador.selectedIndex === -1) {
        selCoordenador.value = "";
    }
    preencherTurnosDaAtribuicao();
}

// LISTA
function desenharTabela() {
    const linhas = coordenadores.map((c) => ({
        nome: c.nome,
        username: c.username,
        turno: c.turno || "—",
        conta: c.deveAlterarSenha ? "Palavra-passe temporária" : "Palavra-passe definida",
        estado: c.activo ? "Activo" : "Desactivado"
    }));

    criarTabela({
        contentor: document.getElementById("tabelaCoordenadores"),
        titulo: "Coordenadores registados",
        colunas: [
            { chave: "nome", rotulo: "Nome" },
            { chave: "username", rotulo: "Nome de utilizador" },
            { chave: "turno", rotulo: "Turno" },
            { chave: "conta", rotulo: "Palavra-passe" },
            { chave: "estado", rotulo: "Estado" }
        ],
        linhas: linhas,
        filtros: ["turno", "conta", "estado"]
    });
}

async function carregar() {
    try {
        [coordenadores, turnos] = await Promise.all([
            consultar(ENDPOINT_COORDENADORES),
            consultar(ENDPOINT_TURNOS)
        ]);

        desenharTabela();
        preencherAtribuicao();

    } catch (erro) {
        tratarErroGeral(erro);
    }
}

function tratarErroGeral(erro) {
    if (erro.status === 401) {
        window.location.href = "/login.html";
        return;
    }
    if (erro.status === 403) {
        // Sem permissão (ou palavra-passe temporária por trocar): esconde tudo
        botaoNovo.disabled = true;
        areaFormulario.hidden = true;
        formAtribuir.hidden = true;
        document.getElementById("tabelaCoordenadores").textContent = "";
    }
    mostrarMensagem(erro.message);
}

// FORMULÁRIO DE REGISTO
function mostrarFormulario() {
    limparMensagem();
    limparErrosDoFormulario();
    formulario.reset();
    preencherTurnosDoFormulario();
    areaFormulario.hidden = false;
    document.getElementById("nome").focus();
}

function esconderFormulario() {
    areaFormulario.hidden = true;
    limparErrosDoFormulario();
    formulario.reset();
}

// Validação no navegador. A que conta é a do servidor, que repete estas regras.
function validarFormulario() {
    const erros = {};

    const nome = formulario.nome.value.trim();
    if (!nome) {
        erros.nome = "Escreva o nome completo do coordenador.";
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
        erros.senha = "Escreva uma palavra-passe temporária, ou use «Gerar».";
    } else if (senha.length < 8) {
        erros.senha =
            "A palavra-passe deve ter pelo menos 8 caracteres. Acrescente mais caracteres.";
    } else if (senha.length > 72) {
        erros.senha = "A palavra-passe não pode ter mais de 72 caracteres.";
    }

    return erros;
}

formulario.addEventListener("submit", async (evento) => {
    evento.preventDefault();
    limparMensagem();
    limparErrosDoFormulario();

    const erros = validarFormulario();
    const camposComErro = CAMPOS.filter((campo) => erros[campo]);

    if (camposComErro.length > 0) {
        camposComErro.forEach((campo) =>
            mostrarErro(document.getElementById(campo), erros[campo]));
        document.getElementById(camposComErro[0]).focus();
        return;
    }

    const senhaTemporaria = formulario.senha.value;

    const dados = new URLSearchParams();
    dados.append("nome", formulario.nome.value.trim());
    dados.append("username", formulario.username.value.trim());
    dados.append("senha", senhaTemporaria);
    if (campoTurno.value) {
        dados.append("turno_id", campoTurno.value);
    }

    try {
        await cadastrar(ENDPOINT_COORDENADORES, dados);

        esconderFormulario();
        await carregar();

        // A palavra-passe só aparece agora: depois já não se vê em lado nenhum
        mostrarMensagem(
            `Coordenador registado. Palavra-passe temporária: ${senhaTemporaria}. ` +
            "Entregue-a ao coordenador: ele terá de a trocar no primeiro acesso.",
            "success");
        botaoNovo.focus();

    } catch (erro) {
        // O servidor indica o campo errado (por exemplo, turno ocupado)
        const entrada = CAMPOS.includes(erro.campo) ? document.getElementById(erro.campo) : null;
        if (entrada) {
            mostrarErro(entrada, erro.message);
            entrada.focus();
        } else {
            tratarErroGeral(erro);
        }
    }
});

// ATRIBUIR TURNO
selCoordenador.addEventListener("change", () => {
    limparErro(selCoordenador);
    limparErro(selTurno);
    preencherTurnosDaAtribuicao();
});

formAtribuir.addEventListener("submit", async (evento) => {
    evento.preventDefault();
    limparMensagem();
    limparErro(selCoordenador);
    limparErro(selTurno);

    if (!selCoordenador.value) {
        mostrarErro(selCoordenador, "Escolha o coordenador a quem quer atribuir o turno.");
        selCoordenador.focus();
        return;
    }

    const dados = new URLSearchParams();
    dados.append("turno_id", selTurno.value);   // vazio = retirar o turno

    try {
        const resultado = await actualizar(
            `${ENDPOINT_COORDENADORES}/${selCoordenador.value}/turno`, dados);

        await carregar();

        mostrarMensagem(
            resultado.turno
                ? `Turno ${resultado.turno} atribuído a ${resultado.nome}.`
                : `${resultado.nome} ficou sem turno.`,
            "success");

    } catch (erro) {
        if (erro.campo === "turno_id") {
            mostrarErro(selTurno, erro.message);
            selTurno.focus();
        } else {
            tratarErroGeral(erro);
        }
    }
});

// BOTÕES
botaoNovo.addEventListener("click", mostrarFormulario);

document.getElementById("gerarSenha").addEventListener("click", () => {
    formulario.senha.value = gerarSenhaTemporaria();
    limparErro(formulario.senha);
    formulario.senha.focus();
});

document.getElementById("cancelar").addEventListener("click", () => {
    esconderFormulario();
    botaoNovo.focus();
});

// Carregar página
carregar();