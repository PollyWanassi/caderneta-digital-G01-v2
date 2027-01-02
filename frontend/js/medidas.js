const ENDPOINT_MEDIDAS = "/api/medidas";

const formulario = document.getElementById("formMedida");
const listaMedidas = document.getElementById("listaMedidas");
const mensagem = document.getElementById("mensagem");

const medidaId = document.getElementById("medidaId");
const ocorrenciaId = document.getElementById("ocorrenciaId");
const alunoId = document.getElementById("alunoId");
const descricao = document.getElementById("descricao");
const decisao = document.getElementById("decisao");
const dataDecisao = document.getElementById("dataDecisao");
const prazo = document.getElementById("prazo");
const estado = document.getElementById("estado");
const btnCancelar = document.getElementById("btnCancelar");

let medidaEmEdicao = null;


async function carregarMedidas() {

    try {

        const resposta = await fetch(
            ENDPOINT_MEDIDAS
        );

        if (!resposta.ok) {
            throw new Error(
                "Não foi possível carregar as medidas."
            );
        }

        const medidas = await resposta.json();

        listaMedidas.replaceChildren(...medidas.map(criarLinhaMedida));

    } catch (erro) {

        mensagem.textContent = erro.message;
    }
}


formulario.addEventListener(
    "submit",
    async function (evento) {

        evento.preventDefault();

        if (prazo.value < dataDecisao.value) {

            mensagem.textContent =
                "O prazo não pode ser anterior à data da decisão.";

            return;
        }

        const dados = new URLSearchParams();

        dados.append(
            "ocorrenciaId",
            ocorrenciaId.value
        );

        dados.append(
            "alunoId",
            alunoId.value
        );

        dados.append(
            "descricao",
            descricao.value
        );

        dados.append(
            "decisao",
            decisao.value
        );

        dados.append(
            "dataDecisao",
            dataDecisao.value
        );

        dados.append(
            "prazo",
            prazo.value
        );

        dados.append(
            "estado",
            estado.value
        );

        const metodo =
            medidaEmEdicao === null
                ? "POST"
                : "PUT";

        const url =
            medidaEmEdicao === null
                ? ENDPOINT_MEDIDAS
                : `${ENDPOINT_MEDIDAS}/${medidaEmEdicao}`;

        try {

            const resposta = await fetch(
                url,
                {
                    method: metodo,
                    headers: {
                        "Content-Type":
                            "application/x-www-form-urlencoded"
                    },
                    body: dados
                }
            );

            const resultado =
                await resposta.json();

            if (!resposta.ok) {
                throw new Error(
                    resultado.erro
                    || "Não foi possível guardar a medida."
                );
            }

            mensagem.textContent =
                "Medida guardada com sucesso.";

            limparFormulario();

            await carregarMedidas();

        } catch (erro) {

            mensagem.textContent =
                erro.message;
        }
    }
);


async function editarMedida(id) {

    try {

        const resposta = await fetch(
            `${ENDPOINT_MEDIDAS}/${id}`
        );

        const medida =
            await resposta.json();

        if (!resposta.ok) {
            throw new Error(
                medida.erro
                || "Não foi possível consultar a medida."
            );
        }

        medidaEmEdicao = id;

        medidaId.value = medida.id;
        ocorrenciaId.value = medida.ocorrenciaId;
        alunoId.value = medida.alunoId;
        descricao.value = medida.descricao;
        decisao.value = medida.decisao;
        dataDecisao.value = medida.dataDecisao;
        prazo.value = medida.prazo;
        estado.value = medida.estado;

        actualizarOcorrencias();
        ocorrenciaId.value = medida.ocorrenciaId;
        btnCancelar.hidden = false;
        alunoId.focus();

    } catch (erro) {

        mensagem.textContent =
            erro.message;
    }
}


async function cumprirMedida(id) {

    try {

        const resposta = await fetch(
            `${ENDPOINT_MEDIDAS}/${id}/cumprir`,
            {
                method: "PUT"
            }
        );

        const resultado =
            await resposta.json();

        if (!resposta.ok) {
            throw new Error(
                resultado.erro
                || "Não foi possível marcar a medida como cumprida."
            );
        }

        mensagem.textContent =
            "Medida marcada como cumprida.";

        await carregarMedidas();

    } catch (erro) {

        mensagem.textContent =
            erro.message;
    }
}


function removerMedida(id) {

    mostrarConfirmacao(
        "Tem a certeza de que pretende remover esta medida? Esta operação não poderá ser desfeita.",
        async function () {

            try {

                const resposta = await fetch(
                    `${ENDPOINT_MEDIDAS}/${id}`,
                    {
                        method: "DELETE"
                    }
                );

                const resultado =
                    await resposta.json();

                if (!resposta.ok) {
                    throw new Error(
                        resultado.erro
                        || "Não foi possível remover a medida."
                    );
                }

                mensagem.textContent =
                    "Medida removida com sucesso.";

                await carregarMedidas();

            } catch (erro) {

                mensagem.textContent =
                    erro.message;
            }
        }
    );
}


document.getElementById("btnNovaMedida").addEventListener("click", () => {
    limparFormulario();
    alunoId.focus();
});


btnCancelar.addEventListener(
    "click",
    limparFormulario
);


function limparFormulario() {

    formulario.reset();

    medidaId.value = "";

    medidaEmEdicao = null;

    btnCancelar.hidden = true;

    actualizarOcorrencias();
}


// Nomes e datas para as listas e para a tabela
let alunos = [];
let ocorrencias = [];

function nomeDoAluno(id) {
    return alunos.find(a => a.id === id)?.nome ?? `Aluno ${id}`;
}

function textoDaOcorrencia(id) {
    const o = ocorrencias.find(o => o.id === id);
    if (!o) return `Ocorrência ${id}`;
    return `${String(o.dataHora).slice(0, 10)} · ${o.local} · ${o.tipo}`;
}

// Só mostra as ocorrências em que o aluno escolhido participou
function actualizarOcorrencias() {
    const aluno = Number(alunoId.value);
    const anterior = ocorrenciaId.value;

    ocorrenciaId.replaceChildren(
        new Option("Seleccione a ocorrência", ""),
        ...ocorrencias
            .filter(o => !aluno || o.alunos.some(a => a.alunoId === aluno))
            .map(o => new Option(textoDaOcorrencia(o.id), o.id))
    );

    ocorrenciaId.value = anterior;
    if (ocorrenciaId.selectedIndex < 0) ocorrenciaId.value = "";
}

function criarLinhaMedida(medida) {
    const linha = document.createElement("tr");
    const nome = nomeDoAluno(medida.alunoId);

    [nome, textoDaOcorrencia(medida.ocorrenciaId), medida.descricao,
        medida.decisao, medida.dataDecisao, medida.prazo, medida.estado]
        .forEach(texto => {
            const celula = document.createElement("td");
            celula.textContent = texto;
            linha.append(celula);
        });

    const accoes = document.createElement("td");

    [["Editar", "btn-primary", editarMedida],
        ["Cumprir", "btn-success", cumprirMedida],
        ["Remover", "btn-danger", removerMedida]]
        .forEach(([texto, classe, accao]) => {
            const botao = document.createElement("button");
            botao.type = "button";
            botao.className = `btn btn-sm ${classe} me-1`;
            botao.textContent = texto;
            botao.setAttribute("aria-label", `${texto} medida de ${nome}`);
            botao.addEventListener("click", () => accao(medida.id));
            accoes.append(botao);
        });

    linha.append(accoes);
    return linha;
}

async function lerJson(url) {
    const resposta = await fetch(url);
    const dados = await resposta.json();
    if (!resposta.ok) {
        throw new Error(dados.erro || "Não foi possível carregar os dados.");
    }
    return dados;
}

async function iniciarPagina() {
    try {
        const utilizador = await lerJson("/api/eu");
        const filtro = utilizador.turnoId
            ? `?turnoId=${utilizador.turnoId}` : "";

        [alunos, ocorrencias] = await Promise.all([
            lerJson(`/api/alunos${filtro}`),
            lerJson("/api/ocorrencias")
        ]);

        alunoId.append(...alunos.map(a =>
            new Option(`${a.nome} (${a.numeroProcesso})`, a.id)));
        actualizarOcorrencias();

    } catch (erro) {
        mensagem.textContent = erro.message;
    }

    await carregarMedidas();
}

alunoId.addEventListener("change", actualizarOcorrencias);

iniciarPagina();
