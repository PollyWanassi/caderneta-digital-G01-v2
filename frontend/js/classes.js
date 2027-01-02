const ENDPOINT_CLASSES = "/classes";

const listaClasses = document.getElementById("listaClasses");
const formulario = document.getElementById("formClasse");
const areaFormulario = document.getElementById("areaFormulario");
const campoNome = document.getElementById("nome");
const mensagem = document.getElementById("mensagem");

let classeEmEdicao = null;

function mostrarMensagem(texto, tipo = "danger") {
    mensagem.textContent = texto;
    mensagem.className = `alert alert-${tipo} mb-3`;
}

function limparMensagem() {
    mensagem.textContent = "";
    mensagem.className = "mb-3";
}

function mostrarFormulario(classe = null) {
    limparMensagem();
    areaFormulario.hidden = false;

    if (classe) {
        classeEmEdicao = classe.id;
        campoNome.value = classe.nome;

        document.getElementById("tituloFormulario")
            .textContent = "Editar Classe";
    } else {
        classeEmEdicao = null;
        formulario.reset();

        document.getElementById("tituloFormulario")
            .textContent = "Registar Classe";
    }

    campoNome.focus();
}

function esconderFormulario() {
    // Se o foco estava no formulário, volta ao botão que o abre
    if (document.activeElement?.closest("form")) {
        setTimeout(() => document.getElementById("novaClasse").focus());
    }

    areaFormulario.hidden = true;
    formulario.reset();
    classeEmEdicao = null;
}

// LISTAR CLASSES
async function listarClasses() {
    listaClasses.innerHTML = "";

    try {
        const classes = await consultar(ENDPOINT_CLASSES);

        if (!classes || classes.length === 0) {
            const linha = document.createElement("tr");
            const celula = document.createElement("td");

            celula.colSpan = 3;
            celula.textContent = "Ainda não existem classes registadas.";

            linha.appendChild(celula);
            listaClasses.appendChild(linha);
            return;
        }

        classes.forEach(classe => {
            const linha = document.createElement("tr");

            const colunaId = document.createElement("td");
            colunaId.textContent = classe.id;

            const colunaNome = document.createElement("td");
            colunaNome.textContent = classe.nome;

            const colunaAcoes = document.createElement("td");

            const botaoEditar = document.createElement("button");
            botaoEditar.type = "button";
            botaoEditar.textContent = "Editar";
            botaoEditar.className = "btn btn-warning btn-sm me-2";
            botaoEditar.setAttribute(
                "aria-label",
                `Editar classe ${classe.nome}`
            );

            botaoEditar.addEventListener("click", () => {
                mostrarFormulario(classe);
            });

            const botaoRemover = document.createElement("button");
            botaoRemover.type = "button";
            botaoRemover.textContent = "Remover";
            botaoRemover.className = "btn btn-danger btn-sm";
            botaoRemover.setAttribute(
                "aria-label",
                `Remover classe ${classe.nome}`
            );

            botaoRemover.addEventListener("click", () => {
                removerClasse(classe);
            });

            colunaAcoes.append(botaoEditar, botaoRemover);
            linha.append(colunaId, colunaNome, colunaAcoes);

            listaClasses.appendChild(linha);
        });

    } catch (erro) {
        mostrarMensagem(erro.message);
    }
}

// REGISTAR E EDITAR CLASSE
formulario.addEventListener("submit", async (evento) => {
    evento.preventDefault();
    limparMensagem();

    const nome = campoNome.value.trim();

    if (!nome) {
        mostrarMensagem("O nome da classe é obrigatório.", "warning");
        campoNome.focus();
        return;
    }

    const dados = new URLSearchParams();
    dados.append("nome", nome);

    try {
        if (classeEmEdicao === null) {
            await cadastrar(ENDPOINT_CLASSES, dados);

            mostrarMensagem(
                "Classe registada com sucesso.",
                "success"
            );
        } else {
            await actualizar(
                `${ENDPOINT_CLASSES}/${classeEmEdicao}`,
                dados
            );

            mostrarMensagem(
                "Classe actualizada com sucesso.",
                "success"
            );
        }

        esconderFormulario();
        await listarClasses();

    } catch (erro) {
        mostrarMensagem(erro.message);
    }
});

// REMOVER CLASSE
async function removerClasse(classe) {
    mostrarConfirmacao(
        `Tem a certeza de que pretende remover a classe "${classe.nome}"? Consequência: a classe será eliminada definitivamente. Esta operação não poderá ser desfeita. Se estiver associada a turmas, a remoção será recusada.`,
        async function () {
            limparMensagem();

            try {
                await eliminar(`${ENDPOINT_CLASSES}/${classe.id}`);

                mostrarMensagem(
                    "Classe removida com sucesso.",
                    "success"
                );

                await listarClasses();

            } catch (erro) {
                mostrarMensagem(erro.message);
            }
        }
    );
}

// BOTÕES
document.getElementById("novaClasse")
    .addEventListener("click", () => mostrarFormulario());

document.getElementById("cancelar")
    .addEventListener("click", esconderFormulario);

// CARREGAR PÁGINA
listarClasses();