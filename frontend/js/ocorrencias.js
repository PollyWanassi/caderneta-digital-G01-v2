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
        mostrarMensagem(resposta.mensagem, "success");

    } catch (erro) {
        if (erro.status === 401) {
            window.location.href = "/Login.html";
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
        }
    } catch (erro) {
        if (erro.status === 401) {
            window.location.href = "/Login.html";
        } else {
            mostrarMensagem(erro.message, "danger");
        }
    }
})();
