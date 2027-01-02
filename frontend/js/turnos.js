
const ENDPOINT_TURNOS = "/turnos";

const listaTurnos = document.getElementById("listaTurnos");
const formulario = document.getElementById("formTurno");
const areaFormulario = document.getElementById("areaFormulario");
const campoNome = document.getElementById("nome");
const mensagem = document.getElementById("mensagem");

let turnoEmEdicao = null;

// Apresentar mensagens
function mostrarMensagem(texto, tipo = "danger") {
    mensagem.textContent = texto;
    mensagem.className = `alert alert-${tipo} mb-3`;
}

// Limpar mensagens
function limparMensagem() {
    mensagem.textContent = "";
    mensagem.className = "mb-3";
}

// Mostrar formulário
function mostrarFormulario(turno = null) {
    limparMensagem();

    areaFormulario.hidden = false;

    if (turno) {
        turnoEmEdicao = turno.id;
        campoNome.value = turno.nome;

        document.getElementById("tituloFormulario")
            .textContent = "Editar Turno";
    } else {
        turnoEmEdicao = null;
        formulario.reset();

        document.getElementById("tituloFormulario")
            .textContent = "Registar Turno";
    }

    campoNome.focus();
}

// Esconder formulário
function esconderFormulario() {
    // Se o foco estava no formulário, volta ao botão que o abre
    if (document.activeElement?.closest("form")) {
        setTimeout(() => document.getElementById("novoTurno").focus());
    }

    areaFormulario.hidden = true;
    formulario.reset();
    turnoEmEdicao = null;
}

// LISTAR TURNOS
async function listarTurnos() {
    listaTurnos.innerHTML = "";

    try {
        const turnos = await consultar(ENDPOINT_TURNOS);

        if (!turnos || turnos.length === 0) {
            const linha = document.createElement("tr");
            const celula = document.createElement("td");

            celula.colSpan = 3;
            celula.textContent = "Ainda não existem turnos registados.";

            linha.appendChild(celula);
            listaTurnos.appendChild(linha);
            return;
        }

        turnos.forEach(turno => {
            const linha = document.createElement("tr");

            const colunaId = document.createElement("td");
            colunaId.textContent = turno.id;

            const colunaNome = document.createElement("td");
            colunaNome.textContent = turno.nome;

            const colunaAcoes = document.createElement("td");

            const botaoEditar = document.createElement("button");

            botaoEditar.type = "button";
            botaoEditar.textContent = "Editar";
            botaoEditar.className = "btn btn-warning btn-sm me-2";

            botaoEditar.setAttribute(
                "aria-label",
                `Editar turno ${turno.nome}`
            );

            botaoEditar.addEventListener("click", () => {
                mostrarFormulario(turno);
            });

            const botaoRemover = document.createElement("button");

            botaoRemover.type = "button";
            botaoRemover.textContent = "Remover";
            botaoRemover.className = "btn btn-danger btn-sm";

            botaoRemover.setAttribute(
                "aria-label",
                `Remover turno ${turno.nome}`
            );

            botaoRemover.addEventListener("click", () => {
                removerTurno(turno);
            });

            colunaAcoes.append(
                botaoEditar,
                botaoRemover
            );

            linha.append(
                colunaId,
                colunaNome,
                colunaAcoes
            );

            listaTurnos.appendChild(linha);
        });

    } catch (erro) {
        mostrarMensagem(erro.message);
    }
}

// REGISTAR E EDITAR TURNO
formulario.addEventListener("submit", async (evento) => {

    evento.preventDefault();
    limparMensagem();

    const nome = campoNome.value.trim();

    if (!nome) {
        mostrarMensagem(
            "O nome do turno é obrigatório.",
            "warning"
        );

        campoNome.focus();
        return;
    }

    const dados = new URLSearchParams();

    dados.append("nome", nome);

    try {

        if (turnoEmEdicao === null) {

            await cadastrar(
                ENDPOINT_TURNOS,
                dados
            );

            mostrarMensagem(
                "Turno registado com sucesso.",
                "success"
            );

        } else {

            await actualizar(
                `${ENDPOINT_TURNOS}/${turnoEmEdicao}`,
                dados
            );

            mostrarMensagem(
                "Turno actualizado com sucesso.",
                "success"
            );
        }

        esconderFormulario();

        await listarTurnos();

    } catch (erro) {

        mostrarMensagem(erro.message);
    }
});

// REMOVER TURNO
async function removerTurno(turno) {

    mostrarConfirmacao(
        `Tem a certeza de que pretende remover o turno "${turno.nome}"? Consequência: o turno será eliminado definitivamente. Esta operação não poderá ser desfeita. Se estiver associado a utilizadores, a remoção será recusada.`,
        async function () {

            limparMensagem();

            try {

                await eliminar(
                    `${ENDPOINT_TURNOS}/${turno.id}`
                );

                mostrarMensagem(
                    "Turno removido com sucesso.",
                    "success"
                );

                await listarTurnos();

            } catch (erro) {

                mostrarMensagem(
                    erro.message
                );
            }
        }
    );
}

// BOTÕES
document.getElementById("novoTurno")
    .addEventListener(
        "click",
        () => mostrarFormulario()
    );

document.getElementById("cancelar")
    .addEventListener(
        "click",
        esconderFormulario
    );

// Carregar página
listarTurnos();