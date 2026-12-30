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

        listaMedidas.innerHTML = "";

        medidas.forEach(medida => {

            const linha =
                document.createElement("tr");

            linha.innerHTML = `
                <td>${medida.id}</td>
                <td>${medida.alunoId}</td>
                <td>${medida.ocorrenciaId}</td>
                <td>${medida.descricao}</td>
                <td>${medida.decisao}</td>
                <td>${medida.dataDecisao}</td>
                <td>${medida.prazo}</td>
                <td>${medida.estado}</td>

                <td>

                    <button
                        class="btn btn-sm btn-primary me-1"
                        onclick="editarMedida(${medida.id})">
                        Editar
                    </button>

                    <button
                        class="btn btn-sm btn-success me-1"
                        onclick="cumprirMedida(${medida.id})">
                        Cumprir
                    </button>

                    <button
                        class="btn btn-sm btn-danger"
                        onclick="removerMedida(${medida.id})">
                        Remover
                    </button>

                </td>
            `;

            listaMedidas.appendChild(linha);
        });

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
                    resultado.mensagem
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
                medida.mensagem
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

        btnCancelar.hidden = false;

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
                resultado.mensagem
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
                        resultado.mensagem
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


btnCancelar.addEventListener(
    "click",
    limparFormulario
);


function limparFormulario() {

    formulario.reset();

    medidaId.value = "";

    medidaEmEdicao = null;

    btnCancelar.hidden = true;
}


carregarMedidas();