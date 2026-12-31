
const ENDPOINT_OCORRENCIAS = "/ocorrencias";
const ENDPOINT_ALUNOS = "/alunos";

const formulario = document.getElementById("formOcorrencia");
const mensagem = document.getElementById("mensagem");
const botaoGuardar = document.getElementById("guardar");

const listaAlunos = document.getElementById("listaAlunos");
const estadoAlunos = document.getElementById("estadoAlunos");
const filtroAlunos = document.getElementById("filtroAlunos");

const parametros = new URLSearchParams(window.location.search);
const ocorrenciaId = parametros.get("id");

let alunos = [];
let ocorrenciaCarregada = false;

function mostrarMensagem(texto, tipo) {
    mensagem.textContent = texto;
    mensagem.className = `alert alert-${tipo}`;
    mensagem.scrollIntoView({ block: "nearest" });
}

function limparErros() {
    mensagem.textContent = "";
    mensagem.className = "";

    formulario.querySelectorAll(".is-invalid").forEach(campo => {
        campo.classList.remove("is-invalid");
        campo.removeAttribute("aria-invalid");
    });

    formulario.querySelectorAll(".invalid-feedback").forEach(erro => {
        erro.textContent = "";
    });
}

function marcarErro(nome, texto) {
    const campo = formulario.elements[nome];

    if (!campo) {
        mostrarMensagem(texto, "danger");
        return;
    }

    campo.classList.add("is-invalid");
    campo.setAttribute("aria-invalid", "true");

    const elementoErro = document.getElementById(`erro-${nome}`);

    if (elementoErro) {
        elementoErro.textContent = texto;
    }
}

function validar() {
    const erros = [];

    for (const campo of formulario.querySelectorAll("[required]")) {
        const valor = campo.value.trim();
        let texto = "";

        if (!valor) {
            texto = "Preencha este campo.";
        } else if (
            campo.name === "descricao" &&
            valor.length < 10
        ) {
            texto = "Escreva pelo menos 10 caracteres.";
        } else if (!campo.validity.valid) {
            texto = "O valor ou formato não é válido.";
        }

        if (texto) {
            marcarErro(campo.name, texto);
            erros.push(campo);
        }
    }

    erros[0]?.focus();

    return erros.length === 0;
}

function criarLinhaAluno(aluno) {
    const linha = document.createElement("div");
    linha.className = "row g-2 mb-2 align-items-center";

    const rotulo = document.createElement("label");
    rotulo.className = "col-sm-8";
    rotulo.htmlFor = `aluno_${aluno.id}`;
    rotulo.textContent =
        `${aluno.nome} (${aluno.numeroProcesso})`;

    const coluna = document.createElement("div");
    coluna.className = "col-sm-4";

    const papel = document.createElement("select");
    papel.className = "form-select";
    papel.id = papel.name = `aluno_${aluno.id}`;

    for (const [valor, texto] of [
        ["", "Não envolvido"],
        ["AUTOR", "Autor"],
        ["VITIMA", "Vítima"],
        ["OUTRO", "Outro"]
    ]) {
        papel.add(new Option(texto, valor));
    }

    coluna.append(papel);
    linha.append(rotulo, coluna);

    return linha;
}

async function carregarAlunos(turnoId, alunosEnvolvidos) {
    if (!turnoId) {
        estadoAlunos.textContent =
            "A sua conta não tem turno associado.";
        return;
    }

    try {
        alunos = await consultar(
            `${ENDPOINT_ALUNOS}?turnoId=${encodeURIComponent(turnoId)}`
        );

        listaAlunos.replaceChildren(
            ...alunos.map(criarLinhaAluno)
        );

        const envolvidos = alunosEnvolvidos || [];

        envolvidos.forEach(envolvido => {
            const campo = document.getElementById(
                `aluno_${envolvido.alunoId}`
            );

            if (campo) {
                campo.value = envolvido.papel;
            }
        });

        estadoAlunos.textContent = alunos.length
            ? ""
            : "Não há alunos activos no seu turno.";

    } catch (erro) {
        estadoAlunos.textContent = erro.message;
        throw erro;
    }
}

function preencherFormulario(ocorrencia) {
    if (!ocorrencia.dataHora) {
        throw new Error(
            "A ocorrência não possui uma data e hora válidas."
        );
    }

    const partes = ocorrencia.dataHora.split("T");

    document.getElementById("data").value = partes[0] || "";
    document.getElementById("hora").value =
        (partes[1] || "").substring(0, 5);

    document.getElementById("local").value =
        ocorrencia.local || "";

    document.getElementById("tipo").value =
        ocorrencia.tipo || "";

    document.getElementById("gravidade").value =
        ocorrencia.gravidade || "";

    document.getElementById("descricao").value =
        ocorrencia.descricao || "";
}

function configurarPesquisaAlunos() {
    filtroAlunos.addEventListener("input", () => {
        const procura = filtroAlunos.value.trim().toLowerCase();

        for (const linha of listaAlunos.children) {
            linha.hidden = !linha.querySelector("label")
                .textContent.toLowerCase()
                .includes(procura);
        }
    });

    filtroAlunos.addEventListener("keydown", evento => {
        if (evento.key === "Enter") {
            evento.preventDefault();
        }
    });
}

function tratarErro(erro) {
    if (erro.status === 401) {
        window.location.href = "/login.html";
        return;
    }

    if (erro.campo && formulario.elements[erro.campo]) {
        marcarErro(erro.campo, erro.message);
        formulario.elements[erro.campo].focus();
        return;
    }

    mostrarMensagem(erro.message, "danger");
}

formulario.addEventListener("submit", async evento => {
    evento.preventDefault();

    limparErros();

    if (!ocorrenciaCarregada || !validar()) {
        return;
    }

    botaoGuardar.disabled = true;

    try {
        const dados = new URLSearchParams(
            new FormData(formulario)
        );

        const resposta = await actualizar(
            `${ENDPOINT_OCORRENCIAS}/${ocorrenciaId}`,
            dados
        );

        mostrarMensagem(
            resposta?.mensagem || "Ocorrência actualizada com sucesso.",
            "success"
        );

        // Evita guardar novamente a mesma alteração.
        ocorrenciaCarregada = false;

        setTimeout(() => {
            window.location.href = "consultar-ocorrencias.html";
        }, 1200);

    } catch (erro) {
        tratarErro(erro);
        botaoGuardar.disabled = false;
    }
});

async function iniciarPagina() {
    configurarPesquisaAlunos();

    if (!ocorrenciaId || !/^\d+$/.test(ocorrenciaId)) {
        mostrarMensagem(
            "Identificador da ocorrência inválido.",
            "danger"
        );
        botaoGuardar.disabled = true;
        return;
    }

    botaoGuardar.disabled = true;

    try {
        const utilizador = await consultar("/eu");

        if (utilizador.perfil !== "COORDENADOR") {
            mostrarMensagem(
                "Apenas o Coordenador pode editar ocorrências.",
                "warning"
            );
            return;
        }

        const ocorrencia = await consultar(
            `${ENDPOINT_OCORRENCIAS}/${ocorrenciaId}`
        );

        preencherFormulario(ocorrencia);

        await carregarAlunos(
            utilizador.turnoId,
            ocorrencia.alunos
        );

        ocorrenciaCarregada = true;
        botaoGuardar.disabled = false;

    } catch (erro) {
        tratarErro(erro);
        botaoGuardar.disabled = true;
    }
}

// Impede datas futuras.
const agora = new Date();
agora.setMinutes(
    agora.getMinutes() - agora.getTimezoneOffset()
);

formulario.elements.data.max =
    agora.toISOString().slice(0, 10);

iniciarPagina();
