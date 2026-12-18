function copiarPix() {
    const campoPix = document.getElementById("codigoPix");
    const mensagem = document.getElementById("mensagem");

    if (!campoPix || !campoPix.value.trim()) {
        mensagem.textContent = "Código Pix não disponível.";
        return;
    }

    navigator.clipboard.writeText(campoPix.value)
        .then(() => {
            mensagem.textContent = "Código Pix copiado com sucesso!";
        })
        .catch(() => {
            campoPix.select();
            campoPix.setSelectionRange(0, 99999);

            const copiado = document.execCommand("copy");

            mensagem.textContent = copiado
                ? "Código Pix copiado com sucesso!"
                : "Não foi possível copiar o código Pix.";
        });
}
