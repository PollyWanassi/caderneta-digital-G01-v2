const ENDPOINT_ALUNOS = "/alunos";
const ENDPOINT_TURMAS = "/turmas";

let alunos = [];
let turmas = [];
let alunoEmEdicao = null;
let podeVerHistorico = false;

// Elementos HTML
const botaoNovoAluno = document.getElementById("novoAluno");
const botaoCancelar = document.getElementById("cancelar");
const areaFormulario = document.getElementById("areaFormulario");
const formulario = document.getElementById("formAluno");
const tituloFormulario = document.getElementById("tituloFormulario");
const mensagem = document.getElementById("mensagem");
const listaAlunos = document.getElementById("listaAlunos");
const campoTurma = document.getElementById("turmaId");

const CAMPOS = ["numeroProcesso", "nome", "dataNascimento",
    "sexo", "contacto", "turmaId"];

// Mostra ou limpa o erro junto a um campo
function marcarCampo(id, texto) {
    const campo = document.getElementById(id);
    campo.classList.toggle("is-invalid", Boolean(texto));
    campo.setAttribute("aria-invalid", texto ? "true" : "false");
    document.getElementById(`erro-${id}`).textContent = texto;
}

function limparErros() {
    CAMPOS.forEach(id => marcarCampo(id, ""));
}

// Devolve a mensagem de erro de um campo ("" se estiver correcto)
function validarCampo(id) {
    const valor = document.getElementById(id).value.trim();

    if (id === "dataNascimento") {
        if (!valor) return "Introduza uma data de nascimento completa e válida.";
        const hoje = new Date().toLocaleDateString("sv-SE"); // AAAA-MM-DD
        return valor < hoje ? "" : "A data de nascimento tem de ser anterior a hoje.";
    }

    if (!valor) {
        return {
            numeroProcesso: "Introduza o número de processo.",
            nome: "Introduza o nome do aluno.",
            sexo: "Seleccione o sexo do aluno.",
            contacto: "Introduza o contacto.",
            turmaId: "Seleccione uma turma."
        }[id];
    }

    if (id === "contacto" && !/^9\d{8}$/.test(valor)) {
        return "Escreva 9 algarismos, começando por 9 (ex.: 923000000).";
    }

    return "";
}

// Valida tudo e leva o foco ao primeiro campo errado
function validarFormulario() {
    let primeiro = null;

    CAMPOS.forEach(id => {
        const texto = validarCampo(id);
        marcarCampo(id, texto);
        if (texto && !primeiro) primeiro = id;
    });

    if (primeiro) document.getElementById(primeiro).focus();
    return primeiro === null;
}

// Mostra mensagens ao utilizador
function mostrarMensagem(texto, tipo = "danger") {
    mensagem.innerHTML = `
        <div class="alert alert-${tipo}" role="alert">
            ${escaparHTML(texto)}
        </div>
    `;
}

function limparMensagem() {
    mensagem.innerHTML = "";
}

// Escapa valores antes de os inserir no HTML
function escaparHTML(valor) {
    return String(valor ?? "").replace(/[&<>"']/g, caracter => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#039;"
    })[caracter]);
}

// Abre o formulário
function mostrarFormulario() {
    areaFormulario.hidden = false;
    document.getElementById("numeroProcesso").focus({ preventScroll: true });
    areaFormulario.scrollIntoView({
        behavior: "smooth",
        block: "start"
    });
}

// Fecha e limpa o formulário
function esconderFormulario() {
    areaFormulario.hidden = true;
    formulario.reset();
    limparErros();
    alunoEmEdicao = null;
    tituloFormulario.textContent = "Registar Aluno";
}

// Prepara o formulário para um novo aluno
function novoAluno() {
    limparMensagem();
    esconderFormulario();
    mostrarFormulario();
}

// Carrega as turmas disponíveis
async function carregarTurmas() {
    try {
        turmas = await consultar(ENDPOINT_TURMAS);

        campoTurma.innerHTML =
            '<option value="">Seleccione uma turma</option>';

        turmas.forEach(turma => {
            const opcao = document.createElement("option");
            opcao.value = turma.id;
            opcao.textContent = turma.nome;
            campoTurma.appendChild(opcao);
        });

    } catch (erro) {
        console.error("Erro ao carregar turmas:", erro);
        mostrarMensagem(
            "Não foi possível carregar as turmas. A consulta de turmas ainda precisa de estar disponível no servidor."
        );
    }
}

// Obtém o nome da turma de um aluno
function nomeDaTurma(turmaId) {
    const turma = turmas.find(
        item => Number(item.id) === Number(turmaId)
    );

    return turma ? turma.nome : `Turma ${turmaId}`;
}

// Botões de cada linha
function botoesAluno(aluno) {
    const botoes = [
        ["editar", "Editar", "btn btn-sm btn-warning me-1"],
        ["eliminar", "Desactivar", "btn btn-sm btn-danger"]
    ].map(([acao, texto, classe]) => {
        const botao = document.createElement("button");
        botao.type = "button";
        botao.className = classe;
        botao.textContent = texto;
        botao.dataset.acao = acao;
        botao.dataset.id = aluno.id;
        botao.setAttribute("aria-label", `${texto} ${aluno.nome}`);
        return botao;
    });

    if (podeVerHistorico) {
        const ligacao = document.createElement("a");
        ligacao.className = "btn btn-sm btn-outline-primary me-1";
        ligacao.href = `historico.html?aluno=${aluno.id}`;
        ligacao.textContent = "Histórico";
        ligacao.setAttribute("aria-label", `Histórico de ${aluno.nome}`);
        botoes.unshift(ligacao);
    }

    return botoes;
}

// Lista os alunos
async function listarAlunos() {
    try {
        alunos = await consultar(ENDPOINT_ALUNOS);

        if (!alunos.length) {
            listaAlunos.textContent = "Não existem alunos registados.";
            return;
        }

        criarTabela({
            contentor: listaAlunos,
            titulo: "Lista de alunos",
            colunas: [
                { chave: "numeroProcesso", rotulo: "N.º Processo" },
                { chave: "nome", rotulo: "Nome" },
                { chave: "dataNascimento", rotulo: "Data de nascimento" },
                { chave: "sexo", rotulo: "Sexo" },
                { chave: "contacto", rotulo: "Contacto" },
                { chave: "turma", rotulo: "Turma" },
                { chave: "acoes", rotulo: "Acções", celula: botoesAluno }
            ],
            linhas: alunos.map(a => ({ ...a, turma: nomeDaTurma(a.turmaId) })),
            filtros: ["turma"]
        });

    } catch (erro) {
        console.error("Erro ao listar alunos:", erro);
        listaAlunos.textContent = "Não foi possível carregar os alunos.";
    }
}

// Preenche os campos para editar um aluno
async function editarAluno(id) {
    try {
        limparMensagem();

        const aluno = await consultar(`${ENDPOINT_ALUNOS}/${id}`);

        alunoEmEdicao = id;

        document.getElementById("numeroProcesso").value =
            aluno.numeroProcesso;

        document.getElementById("nome").value = aluno.nome;

        document.getElementById("dataNascimento").value =
            aluno.dataNascimento;

        document.getElementById("sexo").value =
            aluno.sexo;

        document.getElementById("contacto").value =
            aluno.contacto;

        campoTurma.value = aluno.turmaId;

        tituloFormulario.textContent = "Actualizar Aluno";

        limparErros();
        mostrarFormulario();

    } catch (erro) {
        mostrarMensagem(
            erro.message || "Não foi possível consultar o aluno."
        );
    }
}

// Regista ou actualiza um aluno
async function guardarAluno(evento) {
    evento.preventDefault();
    limparMensagem();

    if (!validarFormulario()) return;

    const dados = new URLSearchParams();

    dados.append(
        "numeroProcesso",
        document.getElementById("numeroProcesso").value.trim()
    );

    dados.append(
        "nome",
        document.getElementById("nome").value.trim()
    );

    dados.append(
        "dataNascimento",
        document.getElementById("dataNascimento").value
    );

    dados.append(
        "sexo",
        document.getElementById("sexo").value
    );

    dados.append(
        "contacto",
        document.getElementById("contacto").value.trim()
    );

    dados.append(
        "turmaId",
        campoTurma.value
    );

    try {

        if (alunoEmEdicao === null) {

            await cadastrar(
                ENDPOINT_ALUNOS,
                dados
            );

            mostrarMensagem(
                "Aluno registado com sucesso!",
                "success"
            );

        } else {

            await actualizar(
                `${ENDPOINT_ALUNOS}/${alunoEmEdicao}`,
                dados
            );

            mostrarMensagem(
                "Aluno actualizado com sucesso!",
                "success"
            );
        }

        esconderFormulario();
        botaoNovoAluno.focus();

        await listarAlunos();

    } catch (erro) {
        if (CAMPOS.includes(erro.campo)) {
            marcarCampo(erro.campo, erro.message);
            document.getElementById(erro.campo).focus();
            return;
        }

        mostrarMensagem(
            erro.message || "Não foi possível guardar o aluno."
        );
    }
}

// Desactiva um aluno após confirmação
async function desactivarAluno(id) {
    const nome = alunos.find(a => Number(a.id) === id)?.nome ?? "este aluno";
    const confirmar = window.confirm(
        `Desactivar ${nome}?\n\nO aluno deixa de aparecer na lista, ` +
        "mas os registos dele mantêm-se."
    );

    mostrarConfirmacao(
        "Ao desactivar este aluno, ele deixará de aparecer como activo. Deseja continuar?",
        async function () {

            try {

                await eliminar(
                    `${ENDPOINT_ALUNOS}/${id}`
                );

        await listarAlunos();
        botaoNovoAluno.focus();

                await listarAlunos();

            } catch (erro) {

                mostrarMensagem(
                    erro.message ||
                    "Não foi possível desactivar o aluno."
                );
            }
        }
    );
}

// Eventos dos botões
botaoNovoAluno.addEventListener("click", novoAluno);

botaoCancelar.addEventListener("click", () => {
    esconderFormulario();
    limparMensagem();
    botaoNovoAluno.focus();
});

// Ao corrigir um campo marcado, actualiza o erro
formulario.addEventListener("input", evento => {
    const campo = evento.target;
    if (campo.classList.contains("is-invalid")) {
        marcarCampo(campo.id, validarCampo(campo.id));
    }
});

formulario.addEventListener(
    "submit",
    guardarAluno
);

// Eventos dos botões da tabela
listaAlunos.addEventListener(
    "click",
    evento => {

        const botao =
            evento.target.closest("button[data-acao]");

        if (!botao) return;

        const id =
            Number(botao.dataset.id);

        if (botao.dataset.acao === "editar") {
            editarAluno(id);
        }

        if (botao.dataset.acao === "eliminar") {
            desactivarAluno(id);
        }
    }
);

// Inicialização da página
async function iniciarPagina() {

    try {
        const utilizador = await consultar("/eu");
        podeVerHistorico = utilizador.perfil === "COORDENADOR";
    } catch (erro) {
        console.error("Erro ao verificar a sessão:", erro);
    }

    await carregarTurmas();
    await listarAlunos();

}

iniciarPagina();