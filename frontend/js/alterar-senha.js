const CAMPOS = ["senha_actual", "nova_senha", "confirmacao"];

const formulario = document.getElementById("formSenha");
const mensagem = document.getElementById("mensagem");
const introducao = document.getElementById("introducao");
const ligacaoVoltar = document.getElementById("voltar");

// MENSAGENS GERAIS
function mostrarMensagem(texto, tipo = "danger") {
    mensagem.textContent = texto;
    mensagem.className = `alert alert-${tipo} mb-3`;
}

function limparMensagem() {
    mensagem.textContent = "";
    mensagem.className = "mb-3";
}

// ERROS JUNTO AO CAMPO
function limparErros() {
    CAMPOS.forEach((campo) => {
        const entrada = document.getElementById(campo);
        entrada.classList.remove("is-invalid");
        entrada.removeAttribute("aria-invalid");
        document.getElementById(`erro-${campo}`).textContent = "";
    });
}

function mostrarErroCampo(campo, texto) {
    const entrada = document.getElementById(campo);
    entrada.classList.add("is-invalid");
    entrada.setAttribute("aria-invalid", "true");
    document.getElementById(`erro-${campo}`).textContent = texto;
}

// Validação no navegador. A que conta é a do servidor, que repete estas regras.
function validar() {
    const erros = {};
    const actual = formulario.senha_actual.value;
    const nova = formulario.nova_senha.value;
    const confirmacao = formulario.confirmacao.value;

    if (!actual) {
        erros.senha_actual =
            "Escreva a palavra-passe actual (no primeiro acesso, a temporária).";
    }

    if (!nova) {
        erros.nova_senha = "Escreva a nova palavra-passe.";
    } else if (nova.length < 8) {
        erros.nova_senha =
            "A nova palavra-passe deve ter pelo menos 8 caracteres. Acrescente mais caracteres.";
    } else if (nova.length > 72) {
        erros.nova_senha = "A nova palavra-passe não pode ter mais de 72 caracteres.";
    } else if (nova === actual) {
        erros.nova_senha = "A nova palavra-passe tem de ser diferente da actual.";
    }

    if (!confirmacao) {
        erros.confirmacao = "Repita a nova palavra-passe.";
    } else if (nova && confirmacao !== nova) {
        erros.confirmacao = "A confirmação não coincide com a nova palavra-passe.";
    }

    return erros;
}

// Quem ainda tem a palavra-passe temporária não pode ir a mais lado nenhum
(async () => {
    try {
        const utilizador = await consultar("/eu");

        if (utilizador.deveAlterarSenha) {
            introducao.textContent =
                "A sua palavra-passe é temporária. Escolha uma palavra-passe nova " +
                "para poder usar a aplicação.";
            ligacaoVoltar.hidden = true;
        }

    } catch (erro) {
        if (erro.status === 401) {
            window.location.href = "/login.html";
            return;
        }
        mostrarMensagem(erro.message);
    }
})();

// GUARDAR
formulario.addEventListener("submit", async (evento) => {
    evento.preventDefault();
    limparMensagem();
    limparErros();

    const erros = validar();
    const camposComErro = CAMPOS.filter((campo) => erros[campo]);

    if (camposComErro.length > 0) {
        camposComErro.forEach((campo) => mostrarErroCampo(campo, erros[campo]));
        document.getElementById(camposComErro[0]).focus();
        return;
    }

    const dados = new URLSearchParams();
    dados.append("senha_actual", formulario.senha_actual.value);
    dados.append("nova_senha", formulario.nova_senha.value);
    dados.append("confirmacao", formulario.confirmacao.value);

    try {
        await cadastrar("/alterar-senha", dados);

        formulario.reset();
        document.getElementById("guardar").disabled = true;
        mostrarMensagem(
            "Palavra-passe alterada. A voltar ao ecrã de início de sessão...", "success");

        // O servidor terminou a sessão: entra-se de novo com a palavra-passe nova
        setTimeout(() => { window.location.href = "/login.html"; }, 2500);

    } catch (erro) {
        if (CAMPOS.includes(erro.campo)) {
            mostrarErroCampo(erro.campo, erro.message);
            document.getElementById(erro.campo).focus();
        } else if (erro.status === 401) {
            window.location.href = "/login.html";
        } else {
            mostrarMensagem(erro.message);
        }
    }
});