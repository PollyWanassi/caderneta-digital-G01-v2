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
        aoConfirmar();

        const modal = bootstrap.Modal.getInstance(modalElement);
        if (modal) {
            modal.hide();
        }
    };

    const modal = new bootstrap.Modal(modalElement);
    modal.show();
}