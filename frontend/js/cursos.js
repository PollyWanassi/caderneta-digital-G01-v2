const ENDPOINT_CURSOS = "/cursos";

const listaCursos = document.getElementById("listaCursos");
const formulario = document.getElementById("formCurso");
const areaFormulario = document.getElementById("areaFormulario");
const campoNome = document.getElementById("nome");
const mensagem = document.getElementById("mensagem");

let cursoEmEdicao = null;

function mostrarMensagem(texto, tipo = "danger") {
    mensagem.textContent = texto;
    mensagem.className = "alert alert-" + tipo + " mb-3";
}

function limparMensagem() {
    mensagem.textContent = "";
    mensagem.className = "mb-3";
}

function mostrarFormulario(curso = null) {
    limparMensagem();
    areaFormulario.hidden = false;

    if (curso) {
        cursoEmEdicao = curso.id;
        campoNome.value = curso.nome;

        document.getElementById("tituloFormulario")
            .textContent = "Editar Curso";
    } else {
        cursoEmEdicao = null;
        formulario.reset();

        document.getElementById("tituloFormulario")
            .textContent = "Registar Curso";
    }

    campoNome.focus();
}

function esconderFormulario() {
    // Se o foco estava no formulário, volta ao botão que o abre
    if (document.activeElement?.closest("form")) {
        setTimeout(() => document.getElementById("novoCurso").focus());
    }

    areaFormulario.hidden = true;
    formulario.reset();
    cursoEmEdicao = null;
}

// LISTAR CURSOS
async function listarCursos() {
    listaCursos.innerHTML = "";

    try {
        const cursos = await consultar(ENDPOINT_CURSOS);

        if (!cursos || cursos.length === 0) {
            const linha = document.createElement("tr");
            const celula = document.createElement("td");

            celula.colSpan = 3;
            celula.textContent = "Ainda não existem cursos registados.";

            linha.appendChild(celula);
            listaCursos.appendChild(linha);
            return;
        }

        cursos.forEach(curso => {
            const linha = document.createElement("tr");

            const colunaId = document.createElement("td");
            colunaId.textContent = curso.id;

            const colunaNome = document.createElement("td");
            colunaNome.textContent = curso.nome;

            const colunaAcoes = document.createElement("td");

            const botaoEditar = document.createElement("button");
            botaoEditar.type = "button";
            botaoEditar.textContent = "Editar";
            botaoEditar.className = "btn btn-warning btn-sm me-2";
            botaoEditar.setAttribute(
                "aria-label",
                `Editar curso ${curso.nome}`
            );

            botaoEditar.addEventListener("click", () => {
                mostrarFormulario(curso);
            });

            const botaoRemover = document.createElement("button");
            botaoRemover.type = "button";
            botaoRemover.textContent = "Remover";
            botaoRemover.className = "btn btn-danger btn-sm";
            botaoRemover.setAttribute(
                "aria-label",
                `Remover curso ${curso.nome}`
            );

            botaoRemover.addEventListener("click", () => {
                removerCurso(curso);
            });

            colunaAcoes.append(botaoEditar, botaoRemover);
            linha.append(colunaId, colunaNome, colunaAcoes);

            listaCursos.appendChild(linha);
        });

    } catch (erro) {
        mostrarMensagem(erro.message);
    }
}

// REGISTAR E EDITAR CURSO
formulario.addEventListener("submit", async (evento) => {
    evento.preventDefault();
    limparMensagem();

    const nome = campoNome.value.trim();

    if (!nome) {
        mostrarMensagem("O nome do curso é obrigatório.", "warning");
        campoNome.focus();
        return;
    }

    const dados = new URLSearchParams();
    dados.append("nome", nome);

    try {
        if (cursoEmEdicao === null) {
            await cadastrar(ENDPOINT_CURSOS, dados);

            mostrarMensagem(
                "Curso registado com sucesso.",
                "success"
            );
        } else {
            await actualizar(
                `${ENDPOINT_CURSOS}/${cursoEmEdicao}`,
                dados
            );

            mostrarMensagem(
                "Curso actualizado com sucesso.",
                "success"
            );
        }

        esconderFormulario();
        await listarCursos();

    } catch (erro) {
        mostrarMensagem(erro.message);
    }
});

// REMOVER CURSO
async function removerCurso(curso) {
    mostrarConfirmacao(
        `Tem a certeza de que pretende remover o curso "${curso.nome}"? Consequência: o curso será eliminado definitivamente. Esta operação não poderá ser desfeita. Se estiver associado a turmas, a remoção será recusada.`,
        async function () {
            limparMensagem();

            try {
                await eliminar(`${ENDPOINT_CURSOS}/${curso.id}`);

                mostrarMensagem(
                    "Curso removido com sucesso.",
                    "success"
                );

                await listarCursos();

            } catch (erro) {
                mostrarMensagem(erro.message);
            }
        }
    );
}

// BOTÕES
document.getElementById("novoCurso")
    .addEventListener("click", () => mostrarFormulario());

document.getElementById("cancelar")
    .addEventListener("click", esconderFormulario);

// CARREGAR PÁGINA
listarCursos();