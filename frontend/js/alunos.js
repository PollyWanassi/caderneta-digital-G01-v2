const ENDPOINT_ALUNOS = "/alunos";
const ENDPOINT_TURMAS = "/turmas";

let alunos = [];
let turmas = [];
let alunoEmEdicao = null;

// Elementos HTML
const botaoNovoAluno = document.getElementById("novoAluno");
const botaoCancelar = document.getElementById("cancelar");
const areaFormulario = document.getElementById("areaFormulario");
const formulario = document.getElementById("formAluno");
const tituloFormulario = document.getElementById("tituloFormulario");
const mensagem = document.getElementById("mensagem");
const listaAlunos = document.getElementById("listaAlunos");
const campoTurma = document.getElementById("turmaId");

// Mostra mensagens ao utilizador
function mostrarMensagem(texto, tipo = "danger") {
    mensagem.innerHTML = `
        <div class="alert alert-${tipo}" role="alert">
            ${texto}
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
    areaFormulario.scrollIntoView({
        behavior: "smooth",
        block: "start"
    });
}

// Fecha e limpa o formulário
function esconderFormulario() {
    areaFormulario.hidden = true;
    formulario.reset();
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

// Lista os alunos
async function listarAlunos() {
    try {
        alunos = await consultar(ENDPOINT_ALUNOS);

        listaAlunos.innerHTML = "";

        if (!alunos.length) {
            listaAlunos.innerHTML = `
                <tr>
                    <td colspan="8" class="text-center">
                        Não existem alunos registados.
                    </td>
                </tr>
            `;
            return;
        }

        alunos.forEach(aluno => {
            const linha = document.createElement("tr");

            linha.innerHTML = `
                <td>${escaparHTML(aluno.id)}</td>
                <td>${escaparHTML(aluno.numeroProcesso)}</td>
                <td>${escaparHTML(aluno.nome)}</td>
                <td>${escaparHTML(aluno.dataNascimento)}</td>
                <td>${escaparHTML(aluno.sexo)}</td>
                <td>${escaparHTML(aluno.contacto)}</td>
                <td>${escaparHTML(nomeDaTurma(aluno.turmaId))}</td>
                <td>
                    <button class="btn btn-sm btn-warning me-1"
                            data-acao="editar"
                            data-id="${Number(aluno.id)}">
                        Editar
                    </button>

                    <button class="btn btn-sm btn-danger"
                            data-acao="eliminar"
                            data-id="${Number(aluno.id)}">
                        Desactivar
                    </button>
                </td>
            `;

            listaAlunos.appendChild(linha);
        });

    } catch (erro) {
        console.error("Erro ao listar alunos:", erro);

        listaAlunos.innerHTML = `
            <tr>
                <td colspan="8" class="text-center text-danger">
                    Não foi possível carregar os alunos.
                </td>
            </tr>
        `;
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

        await listarAlunos();

    } catch (erro) {

        mostrarMensagem(
            erro.message || "Não foi possível guardar o aluno."
        );
    }
}

// Desactiva um aluno após confirmação
async function desactivarAluno(id) {

    mostrarConfirmacao(
        "Ao desactivar este aluno, ele deixará de aparecer como activo. Deseja continuar?",
        async function () {

            try {

                await eliminar(
                    `${ENDPOINT_ALUNOS}/${id}`
                );

                mostrarMensagem(
                    "Aluno desactivado com sucesso!",
                    "success"
                );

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
botaoNovoAluno.addEventListener(
    "click",
    novoAluno
);

botaoCancelar.addEventListener(
    "click",
    () => {
        esconderFormulario();
        limparMensagem();
    }
);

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

    await carregarTurmas();
    await listarAlunos();

}

iniciarPagina();