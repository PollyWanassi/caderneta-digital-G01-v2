const ENDPOINT_ALUNOS = "/alunos";
const ENDPOINT_TURMAS = "/turmas";
const ENDPOINT_CURSOS = "/cursos";
const ENDPOINT_CLASSES = "/classes";

const listaTurmas = document.getElementById("listaTurmas");
const formulario = document.getElementById("formTurma");
const areaFormulario = document.getElementById("areaFormulario");
const campoNome = document.getElementById("nome");
const campoAnoLectivo = document.getElementById("anoLectivo");
const campoCurso = document.getElementById("cursoId");
const campoClasse = document.getElementById("classeId");
const mensagem = document.getElementById("mensagem");

let turmaEmEdicao = null;
let cursosDisponiveis = [];
let classesDisponiveis = [];

let turmaSeleccionada = null;

const areaAlunos = document.getElementById("areaAlunos");
const listaAlunos = document.getElementById("listaAlunos");
const nomeTurmaAlunos = document.getElementById("nomeTurmaAlunos");
const btnAssociarAluno = document.getElementById("btnAssociarAluno");

const modalAlunoElemento = document.getElementById("modalAluno");
const formAluno = document.getElementById("formAluno");
const campoAluno = document.getElementById("alunoId");

let alunosDisponiveis = [];

function mostrarMensagem(texto, tipo = "danger") {
    mensagem.textContent = texto;
    mensagem.className = "alert alert-" + tipo + " mb-3";
}

function limparMensagem() {
    mensagem.textContent = "";
    mensagem.className = "mb-3";
}

function preencherSelect(campo, elementos, textoInicial) {
    campo.innerHTML = "";

    const opcaoInicial = document.createElement("option");
    opcaoInicial.value = "";
    opcaoInicial.textContent = textoInicial;
    campo.appendChild(opcaoInicial);

    elementos.forEach(elemento => {
        const opcao = document.createElement("option");
        opcao.value = elemento.id;
        opcao.textContent = elemento.nome;
        campo.appendChild(opcao);
    });
}

async function carregarOpcoes() {
    const [cursos, classes] = await Promise.all([
        consultar(ENDPOINT_CURSOS),
        consultar(ENDPOINT_CLASSES)
    ]);

    cursosDisponiveis = cursos || [];
    classesDisponiveis = classes || [];

    preencherSelect(
        campoCurso,
        cursosDisponiveis,
        "Seleccione um curso"
    );

    preencherSelect(
        campoClasse,
        classesDisponiveis,
        "Seleccione uma classe"
    );
}

function obterNome(elementos, id) {
    const elemento = elementos.find(
        item => Number(item.id) === Number(id)
    );

    return elemento ? elemento.nome : "Não encontrado";
}

function mostrarFormulario(turma = null) {
    limparMensagem();
    areaFormulario.hidden = false;

    if (turma) {
        turmaEmEdicao = turma.id;

        campoNome.value = turma.nome;
        campoAnoLectivo.value = turma.anoLectivo;
        campoCurso.value = turma.cursoId;
        campoClasse.value = turma.classeId;

        document.getElementById("tituloFormulario")
            .textContent = "Editar Turma";
    } else {
        turmaEmEdicao = null;
        formulario.reset();

        document.getElementById("tituloFormulario")
            .textContent = "Registar Turma";
    }

    campoNome.focus();
}

function esconderFormulario() {
    // Se o foco estava no formulário, volta ao botão que o abre
    if (document.activeElement?.closest("form")) {
        setTimeout(() => document.getElementById("novaTurma").focus());
    }

    areaFormulario.hidden = true;
    formulario.reset();
    turmaEmEdicao = null;
}

// LISTAR TURMAS
async function listarTurmas() {
    listaTurmas.innerHTML = "";

    try {
        const turmas = await consultar(ENDPOINT_TURMAS);

        if (!turmas || turmas.length === 0) {
            const linha = document.createElement("tr");
            const celula = document.createElement("td");

            celula.colSpan = 6;
            celula.textContent =
                "Ainda não existem turmas registadas neste turno.";

            linha.appendChild(celula);
            listaTurmas.appendChild(linha);
            return;
        }

        turmas.forEach(turma => {
            const linha = document.createElement("tr");

            const colunaId = document.createElement("td");
            colunaId.textContent = turma.id;

            const colunaNome = document.createElement("td");
            colunaNome.textContent = turma.nome;

            const colunaAno = document.createElement("td");
            colunaAno.textContent = turma.anoLectivo;

            const colunaCurso = document.createElement("td");
            colunaCurso.textContent = obterNome(
                cursosDisponiveis,
                turma.cursoId
            );

            const colunaClasse = document.createElement("td");
            colunaClasse.textContent = obterNome(
                classesDisponiveis,
                turma.classeId
            );

            const colunaAcoes = document.createElement("td");

            const botaoAlunos = document.createElement("button");

            botaoAlunos.type = "button";
            botaoAlunos.textContent = "Alunos";
            botaoAlunos.className = "btn btn-primary btn-sm me-2";

            botaoAlunos.addEventListener("click", () => {
                seleccionarTurma(turma);
            });

            const botaoEditar = document.createElement("button");
            botaoEditar.type = "button";
            botaoEditar.textContent = "Editar";
            botaoEditar.className = "btn btn-warning btn-sm me-2";
            botaoEditar.setAttribute(
                "aria-label",
                `Editar turma ${turma.nome}`
            );

            botaoEditar.addEventListener("click", () => {
                mostrarFormulario(turma);
            });

            const botaoRemover = document.createElement("button");
            botaoRemover.type = "button";
            botaoRemover.textContent = "Remover";
            botaoRemover.className = "btn btn-danger btn-sm";
            botaoRemover.setAttribute(
                "aria-label",
                `Remover turma ${turma.nome}`
            );

            botaoRemover.addEventListener("click", () => {
                removerTurma(turma);
            });

            colunaAcoes.append(
            botaoAlunos,
            botaoEditar,
            botaoRemover
        );

            linha.append(
                colunaId,
                colunaNome,
                colunaAno,
                colunaCurso,
                colunaClasse,
                colunaAcoes
            );

            listaTurmas.appendChild(linha);
        });

    } catch (erro) {
        mostrarMensagem(erro.message);
    }
}

async function seleccionarTurma(turma) {

    turmaSeleccionada = turma;

    areaAlunos.hidden = false;

    nomeTurmaAlunos.textContent =
        `${turma.nome} — ${turma.anoLectivo}`;

    await listarAlunos(turma);
}

async function listarAlunos(turma) {

    listaAlunos.innerHTML = "";

    try {

        const alunos = await consultar(
            `${ENDPOINT_TURMAS}/${turma.id}/alunos`
        );

        if (!alunos || alunos.length === 0) {

            const linha = document.createElement("tr");
            const celula = document.createElement("td");

            celula.colSpan = 3;
            celula.textContent =
                "Ainda não existem alunos associados a esta turma.";

            linha.appendChild(celula);
            listaAlunos.appendChild(linha);

            return;
        }

        alunos.forEach(aluno => {

            const linha = document.createElement("tr");

            const colunaProcesso =
                document.createElement("td");

            colunaProcesso.textContent =
                aluno.numeroProcesso;

            const colunaNome =
                document.createElement("td");

            colunaNome.textContent =
                aluno.nome;

            const colunaAcoes =
                document.createElement("td");

            const botaoTransferir =
                document.createElement("button");

            botaoTransferir.type = "button";
            botaoTransferir.textContent = "Transferir";
            botaoTransferir.className =
                "btn btn-warning btn-sm me-2";

            botaoTransferir.addEventListener(
                "click",
                () => transferirAluno(aluno)
            );

            const botaoRemover =
                document.createElement("button");

            botaoRemover.type = "button";
            botaoRemover.textContent = "Remover";
            botaoRemover.className =
                "btn btn-danger btn-sm";

            botaoRemover.addEventListener(
                "click",
                () => removerAluno(aluno)
            );

            colunaAcoes.append(
                botaoTransferir,
                botaoRemover
            );

            linha.append(
                colunaProcesso,
                colunaNome,
                colunaAcoes
            );

            listaAlunos.appendChild(linha);
        });

    } catch (erro) {
        mostrarMensagem(erro.message);
    }
}

async function carregarAlunosDisponiveis() {

    const alunos = await consultar(
        ENDPOINT_ALUNOS
    );

    alunosDisponiveis = alunos || [];

    preencherSelect(
        campoAluno,
        alunosDisponiveis,
        "Seleccione um aluno"
    );
}

btnAssociarAluno.addEventListener(
    "click",
    async () => {

        if (!turmaSeleccionada) {
            mostrarMensagem(
                "Seleccione primeiro uma turma.",
                "warning"
            );
            return;
        }

        try {

            await carregarAlunosDisponiveis();

            formAluno.reset();

            const modal =
                bootstrap.Modal.getOrCreateInstance(
                    modalAlunoElemento
                );

            modal.show();

        } catch (erro) {
            mostrarMensagem(erro.message);
        }
    }
);

formAluno.addEventListener(
    "submit",
    async evento => {

        evento.preventDefault();

        if (!turmaSeleccionada) {
            return;
        }

        const alunoId = campoAluno.value;

        if (!alunoId) {
            mostrarMensagem(
                "Seleccione um aluno.",
                "warning"
            );
            return;
        }

        const dados = new URLSearchParams();

        dados.append("alunoId", alunoId);

        try {

            await cadastrar(
                `${ENDPOINT_TURMAS}/${turmaSeleccionada.id}/alunos`,
                dados
            );

            const modal =
                bootstrap.Modal.getInstance(
                    modalAlunoElemento
                );

            if (modal) {
                modal.hide();
            }

            mostrarMensagem(
                "Aluno associado à turma com sucesso.",
                "success"
            );

            await listarAlunos(
                turmaSeleccionada
            );

        } catch (erro) {
            mostrarMensagem(erro.message);
        }
    }
);

async function transferirAluno(aluno) {

    if (!turmaSeleccionada) {
        return;
    }

    const turmas = await consultar(
        ENDPOINT_TURMAS
    );

    const outrasTurmas = (turmas || []).filter(
        turma =>
            Number(turma.id) !==
            Number(turmaSeleccionada.id)
    );

    if (outrasTurmas.length === 0) {
        mostrarMensagem(
            "Não existem outras turmas disponíveis para transferência.",
            "warning"
        );
        return;
    }

    const opcoes = outrasTurmas
        .map(turma =>
            `${turma.id} - ${turma.nome} (${turma.anoLectivo})`
        )
        .join("\n");

    const escolha = prompt(
        `Indique o ID da turma para transferir ${aluno.nome}:\n\n${opcoes}`
    );

    if (escolha === null) {
        return;
    }

    const turmaDestino = outrasTurmas.find(
        turma =>
            Number(turma.id) ===
            Number(escolha.trim())
    );

    if (!turmaDestino) {
        mostrarMensagem(
            "A turma seleccionada não é válida.",
            "warning"
        );
        return;
    }

    try {

        await actualizar(
            `${ENDPOINT_TURMAS}/${turmaDestino.id}/alunos/${aluno.id}`,
            new URLSearchParams()
        );

        mostrarMensagem(
            "Aluno transferido com sucesso.",
            "success"
        );

        await listarAlunos(
            turmaSeleccionada
        );

    } catch (erro) {
        mostrarMensagem(erro.message);
    }
}

async function removerAluno(aluno) {

    if (!turmaSeleccionada) {
        return;
    }

    mostrarConfirmacao(
        `Tem a certeza de que pretende remover o aluno "${aluno.nome}" desta turma?`,
        async function () {

            try {

                await eliminar(
                    `${ENDPOINT_TURMAS}/${turmaSeleccionada.id}/alunos/${aluno.id}`
                );

                mostrarMensagem(
                    "Aluno removido da turma com sucesso.",
                    "success"
                );

                await listarAlunos(
                    turmaSeleccionada
                );

            } catch (erro) {
                mostrarMensagem(erro.message);
            }
        }
    );
}

// REGISTAR E EDITAR TURMA
formulario.addEventListener("submit", async (evento) => {
    evento.preventDefault();
    limparMensagem();

    const nome = campoNome.value.trim();
    const anoLectivo = campoAnoLectivo.value.trim();
    const cursoId = campoCurso.value;
    const classeId = campoClasse.value;

    if (!nome || !anoLectivo || !cursoId || !classeId) {
        mostrarMensagem(
            "Preencha todos os campos obrigatórios.",
            "warning"
        );
        return;
    }

    const dados = new URLSearchParams();
    dados.append("nome", nome);
    dados.append("anoLectivo", anoLectivo);
    dados.append("cursoId", cursoId);
    dados.append("classeId", classeId);

    try {
        if (turmaEmEdicao === null) {
            await cadastrar(ENDPOINT_TURMAS, dados);

            mostrarMensagem(
                "Turma registada com sucesso.",
                "success"
            );
        } else {
            await actualizar(
                `${ENDPOINT_TURMAS}/${turmaEmEdicao}`,
                dados
            );

            mostrarMensagem(
                "Turma actualizada com sucesso.",
                "success"
            );
        }

        esconderFormulario();
        await listarTurmas();

    } catch (erro) {
        mostrarMensagem(erro.message);
    }
});

// REMOVER TURMA
async function removerTurma(turma) {
    mostrarConfirmacao(
        `Tem a certeza de que pretende remover a turma "${turma.nome}"? Consequência: a turma será eliminada definitivamente. Se existirem alunos associados, a remoção será recusada.`,
        async function () {
            limparMensagem();

            try {
                await eliminar(`${ENDPOINT_TURMAS}/${turma.id}`);

                mostrarMensagem(
                    "Turma removida com sucesso.",
                    "success"
                );

                await listarTurmas();

            } catch (erro) {
                mostrarMensagem(erro.message);
            }
        }
    );
}

// BOTÕES
document.getElementById("novaTurma")
    .addEventListener("click", () => mostrarFormulario());

document.getElementById("cancelar")
    .addEventListener("click", esconderFormulario);

// INICIALIZAÇÃO
async function inicializarPagina() {
    try {
        await carregarOpcoes();
        await listarTurmas();
    } catch (erro) {
        mostrarMensagem(erro.message);
    }
}

inicializarPagina();
