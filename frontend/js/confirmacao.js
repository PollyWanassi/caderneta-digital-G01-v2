function mostrarConfirmacao(mensagem, aoConfirmar) {
    const modalElement = document.getElementById('modalConfirmacao');

    if (!modalElement) {
        console.error('Modal de confirmação não encontrado.');
        return;
    }

    const mensagemElement = document.getElementById('mensagemConfirmacao');
    const botaoConfirmar = document.getElementById('btnConfirmar');

    mensagemElement.textContent = mensagem;

    // Remove eventos anteriores
    botaoConfirmar.onclick = null;

    // Adiciona o novo evento
    botaoConfirmar.onclick = function () {
        accaoConfirmada = true;
        aoConfirmar();

        const modal = bootstrap.Modal.getInstance(modalElement);
        if (modal) {
            modal.hide();
        }
    };

    const modal = new bootstrap.Modal(modalElement);
    modal.show();
}

// Ao fechar um modal, o foco volta ao botão que o abriu.
// Depois de confirmar, a linha pode desaparecer: o foco vai para o título.
let origemDoModal = null;
let accaoConfirmada = false;

document.addEventListener("show.bs.modal", () => {
    origemDoModal = document.activeElement;
    accaoConfirmada = false;
});

document.addEventListener("hidden.bs.modal", () => {
    if (!accaoConfirmada && origemDoModal?.isConnected) {
        origemDoModal.focus();
        return;
    }

    const titulo = document.querySelector("main h1");
    if (titulo) {
        titulo.tabIndex = -1;
        titulo.focus();
    }
});
