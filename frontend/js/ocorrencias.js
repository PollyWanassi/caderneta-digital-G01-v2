const formulario = document.getElementById("formOcorrencia");
const mensagem = document.getElementById("mensagem");
const botaoGuardar = document.getElementById("guardar");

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
}

const listaAlunos = document.getElementById("listaAlunos");
const estadoAlunos = document.getElementById("estadoAlunos");
const filtroAlunos = document.getElementById("filtroAlunos");

function criarLinhaAluno(aluno) {
    const linha = document.createElement("div");
    linha.className = "row g-2 mb-2 align-items-center";

    const rotulo = document.createElement("label");
    rotulo.className = "col-sm-8";
    rotulo.htmlFor = `aluno_${aluno.id}`;
    rotulo.textContent = `${aluno.nome} (${aluno.numeroProcesso})`;

    const coluna = document.createElement("div");
    coluna.className = "col-sm-4";

    const papel = document.createElement("select");
    papel.className = "form-select";
    papel.id = papel.name = `aluno_${aluno.id}`;
    for (const [valor, texto] of [["", "Não envolvido"], ["AUTOR", "Autor"],
                                  ["VITIMA", "Vítima"], ["OUTRO", "Outro"]]) {
        papel.add(new Option(texto, valor));
    }

    coluna.append(papel);
    linha.append(rotulo, coluna);
    return linha;
}

async function carregarAlunos(turnoId) {
    if (!turnoId) {
        estadoAlunos.textContent =
            "A sua conta não tem turno. Peça ao Director para o associar.";
        return;
    }

    try {
        const alunos = await consultar(`/alunos?turnoId=${turnoId}`);
        listaAlunos.replaceChildren(...alunos.map(criarLinhaAluno));
        estadoAlunos.textContent =
            alunos.length ? "" : "Não há alunos activos no seu turno.";
    } catch (erro) {
        estadoAlunos.textContent = erro.message;
    }
}

// Só esconde as linhas: os papéis já escolhidos mantêm-se
filtroAlunos.addEventListener("input", () => {
    const procura = filtroAlunos.value.trim().toLowerCase();
    for (const linha of listaAlunos.children) {
        linha.hidden = !linha.querySelector("label").textContent.toLowerCase().includes(procura);
    }
});

// Enter na pesquisa não deve guardar a ocorrência
filtroAlunos.addEventListener("keydown", (evento) => {
    if (evento.key === "Enter") {
        evento.preventDefault();
    }
});

function marcarErro(nome, texto) {
    const campo = formulario.elements[nome];
    campo.classList.add("is-invalid");
    campo.setAttribute("aria-invalid", "true");
    document.getElementById(`erro-${nome}`).textContent = texto;
}

// Validação no navegador (o servidor volta a validar tudo)
function validar() {
    const erros = [];

    for (const campo of formulario.querySelectorAll("[required]")) {
        const valor = campo.value.trim();
        let texto = "";

        if (!valor) {
            texto = "Preencha este campo.";
        } else if (campo.name === "descricao" && valor.length < 10) {
            texto = "Escreva pelo menos 10 caracteres.";
        } else if (!campo.validity.valid) {
            texto = "O valor ou o formato não é válido.";
        }

        if (texto) {
            marcarErro(campo.name, texto);
            erros.push(campo);
        }
    }

    erros[0]?.focus();
    return erros.length === 0;
}

formulario.addEventListener("submit", async (evento) => {
    evento.preventDefault();
    limparErros();

    if (!validar()) {
        return;
    }

    botaoGuardar.disabled = true; // evita registos repetidos

    try {
        const resposta = await cadastrar(
            "/ocorrencias", new URLSearchParams(new FormData(formulario)));

        formulario.reset();
        filtroAlunos.dispatchEvent(new Event("input"));
        mostrarMensagem(resposta.mensagem, "success");

    } catch (erro) {
        if (erro.status === 401) {
            window.location.href = "/login.html";
        } else if (erro.campo && formulario.elements[erro.campo]) {
            marcarErro(erro.campo, erro.message);
            formulario.elements[erro.campo].focus();
        } else {
            mostrarMensagem(erro.message, "danger");
        }
    } finally {
        botaoGuardar.disabled = false;
    }
});

// Exige sessão iniciada e não deixa escolher datas futuras
(async () => {
    const agora = new Date();
    agora.setMinutes(agora.getMinutes() - agora.getTimezoneOffset());
    formulario.elements.data.max = agora.toISOString().slice(0, 10);

    try {
        const utilizador = await consultar("/eu");

        if (utilizador.perfil !== "COORDENADOR") {
            botaoGuardar.disabled = true;
            mostrarMensagem("Apenas o Coordenador pode registar ocorrências.", "warning");
            estadoAlunos.textContent = "";
        } else {
            await carregarAlunos(utilizador.turnoId);
        }
    } catch (erro) {
        if (erro.status === 401) {
            window.location.href = "/login.html";
        } else {
            mostrarMensagem(erro.message, "danger");
        }
    }
})();
