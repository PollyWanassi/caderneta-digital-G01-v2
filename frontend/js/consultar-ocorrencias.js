
const ENDPOINT_OCORRENCIAS = "/ocorrencias";
const ENDPOINT_ALUNOS = "/alunos";
const ENDPOINT_TURMAS = "/turmas";

const estado = document.getElementById("estado");
const listaOcorrencias = document.getElementById("listaOcorrencias");

const filtroAluno = document.getElementById("filtroAluno");
const filtroTurma = document.getElementById("filtroTurma");
const filtroData = document.getElementById("filtroData");

const detalhes = document.getElementById("detalhes");

let alunos = [];
let turmas = [];

const TIPOS = {
    INDISCIPLINA: "Indisciplina",
    AGRESSAO: "Agressão",
    ATRASO: "Atraso",
    FALTA: "Falta",
    DANO_MATERIAL: "Dano material",
    OUTRO: "Outro"
};

const GRAVIDADES = {
    LEVE: "Leve",
    MODERADA: "Moderada",
    GRAVE: "Grave"
};

function formatarDataHora(valor) {
    const data = new Date(valor);

    if (Number.isNaN(data.getTime())) {
        return { data: valor || "—", hora: "—" };
    }

    return {
        data: data.toLocaleDateString("pt-PT"),
        hora: data.toLocaleTimeString("pt-PT", {
            hour: "2-digit",
            minute: "2-digit"
        })
    };
}

function nomeAluno(id) {
    const aluno = alunos.find(
        a => Number(a.id) === Number(id)
    );

    return aluno ? aluno.nome : `Aluno ${id}`;
}

function nomeTurma(id) {
    const turma = turmas.find(
        t => Number(t.id) === Number(id)
    );

    return turma ? turma.nome : `Turma ${id}`;
}

function preencherFiltros() {
    alunos.forEach(aluno => {
        const opcao = document.createElement("option");
        opcao.value = aluno.id;
        opcao.textContent = aluno.nome;
        filtroAluno.appendChild(opcao);
    });

    turmas.forEach(turma => {
        const opcao = document.createElement("option");
        opcao.value = turma.id;
        opcao.textContent = turma.nome;
        filtroTurma.appendChild(opcao);
    });
}

function mostrarErro(erro) {
    if (erro.status === 401) {
        window.location.href = "/login.html";
        return;
    }

    estado.textContent =
        erro.message || "Não foi possível carregar as ocorrências.";
}

function criarLinhaOcorrencia(ocorrencia) {
    const contentor = document.createElement("div");
    contentor.className = "d-flex flex-wrap gap-2";

    // Botão para consultar
    const botaoConsultar = document.createElement("button");

    botaoConsultar.type = "button";
    botaoConsultar.className =
        "btn btn-sm btn-outline-primary";
    botaoConsultar.textContent = "Consultar";

    botaoConsultar.setAttribute(
        "aria-label",
        `Consultar ocorrência ${ocorrencia.id}`
    );

    botaoConsultar.addEventListener("click", () => {
        consultarDetalhes(ocorrencia.id);
    });

    // Link para editar
    const botaoEditar = document.createElement("a");

    botaoEditar.href =
        `editar-ocorrencia.html?id=${encodeURIComponent(ocorrencia.id)}`;

    botaoEditar.className = "btn btn-sm btn-outline-success";
    botaoEditar.textContent = "Editar";

    botaoEditar.setAttribute(
        "aria-label",
        `Editar ocorrência ${ocorrencia.id}`
    );

    contentor.append(botaoConsultar, botaoEditar);

    // a tabela espera uma lista de elementos
    return [contentor];
}


function prepararOcorrencias(ocorrencias) {
    return ocorrencias.map(ocorrencia => {
        const envolvidos = ocorrencia.alunos || [];

        const nomes = envolvidos.length
            ? envolvidos.map(a => nomeAluno(a.alunoId)).join(", ")
            : "Não indicado";

        const turmasEnvolvidas = [
            ...new Set(
                envolvidos
                    .map(a => alunos.find(
                        aluno => Number(aluno.id) === Number(a.alunoId)
                    )?.turmaId)
                    .filter(id => id !== undefined && id !== null)
            )
        ];

        const nomesTurmas = turmasEnvolvidas.length
            ? turmasEnvolvidas.map(nomeTurma).join(", ")
            : "—";

        return {
            ...ocorrencia,
            data: formatarDataHora(ocorrencia.dataHora).data,
            alunos: nomes,
            turma: nomesTurmas,
            tipo: TIPOS[ocorrencia.tipo] || ocorrencia.tipo,
            gravidade: GRAVIDADES[ocorrencia.gravidade]
                || ocorrencia.gravidade
        };
    });
}

async function carregarOcorrencias() {
    estado.textContent = "A carregar ocorrências...";
    listaOcorrencias.replaceChildren();
    detalhes.hidden = true;

    const parametros = new URLSearchParams();

    if (filtroAluno.value) {
        parametros.set("aluno", filtroAluno.value);
    }

    if (filtroTurma.value) {
        parametros.set("turma", filtroTurma.value);
    }

    if (filtroData.value) {
        parametros.set("data", filtroData.value);
    }

    const endereco = parametros.toString()
        ? `${ENDPOINT_OCORRENCIAS}?${parametros.toString()}`
        : ENDPOINT_OCORRENCIAS;

    try {
        const ocorrencias = await consultar(endereco);

        if (!ocorrencias || ocorrencias.length === 0) {
            estado.textContent =
                "Não existem ocorrências para os filtros seleccionados.";
            return;
        }

        estado.textContent = "";

        criarTabela({
            contentor: listaOcorrencias,
            titulo: "Ocorrências registadas",
            colunas: [
                { chave: "data", rotulo: "Data" },
                { chave: "alunos", rotulo: "Aluno(s)" },
                { chave: "turma", rotulo: "Turma(s)" },
                { chave: "tipo", rotulo: "Tipo" },
                { chave: "gravidade", rotulo: "Gravidade" },
                {
                    chave: "acoes",
                    rotulo: "Acções",
                    celula: criarLinhaOcorrencia
                }
            ],
            linhas: prepararOcorrencias(ocorrencias)
        });

    } catch (erro) {
        mostrarErro(erro);
    }
}

async function consultarDetalhes(id) {
    estado.textContent = "A carregar detalhes...";
    detalhes.hidden = true;

    try {
        const ocorrencia = await consultar(
            `${ENDPOINT_OCORRENCIAS}/${id}`
        );

        const dataHora = formatarDataHora(ocorrencia.dataHora);

        document.getElementById("detalheData").textContent =
            dataHora.data;

        document.getElementById("detalheHora").textContent =
            dataHora.hora;

        document.getElementById("detalheLocal").textContent =
            ocorrencia.local || "—";

        document.getElementById("detalheTipo").textContent =
            TIPOS[ocorrencia.tipo] || ocorrencia.tipo || "—";

        document.getElementById("detalheGravidade").textContent =
            GRAVIDADES[ocorrencia.gravidade]
            || ocorrencia.gravidade || "—";

        document.getElementById("detalheDescricao").textContent =
            ocorrencia.descricao || "Sem descrição.";

        detalhes.hidden = false;
        estado.textContent = "";

        detalhes.scrollIntoView({
            behavior: "smooth",
            block: "start"
        });

        document.getElementById("fecharDetalhes").focus();

    } catch (erro) {
        mostrarErro(erro);
    }
}

document.getElementById("formFiltros")
    .addEventListener("submit", evento => {
        evento.preventDefault();
        carregarOcorrencias();
    });

document.getElementById("limparFiltros")
    .addEventListener("click", () => {
        filtroAluno.value = "";
        filtroTurma.value = "";
        filtroData.value = "";

        carregarOcorrencias();
    });

document.getElementById("fecharDetalhes")
    .addEventListener("click", () => {
        detalhes.hidden = true;
    });

async function iniciarPagina() {
    try {
        const utilizador = await consultar("/eu");

        if (utilizador.perfil !== "COORDENADOR") {
            estado.textContent =
                "Esta página está disponível apenas para coordenadores.";
            return;
        }

        const resultados = await Promise.all([
            consultar(ENDPOINT_ALUNOS),
            consultar(ENDPOINT_TURMAS)
        ]);

        alunos = resultados[0] || [];
        turmas = resultados[1] || [];

        preencherFiltros();

        await carregarOcorrencias();

    } catch (erro) {
        mostrarErro(erro);
    }
}

iniciarPagina();
