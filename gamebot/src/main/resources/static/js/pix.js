// COLOQUE SUA CHAVE PIX ENTRE AS ASPAS.
const CHAVE_PIX = "37c16456-c73e-4e0e-a536-cadeff3c1a65";

// Preenche o campo automaticamente.
document.addEventListener("DOMContentLoaded", () => {
    const campoPix = document.getElementById("codigoPix");

    campoPix.value = CHAVE_PIX;
});

a
async function copiarPix() {
    const campoPix = document.getElementById("codigoPix");
    const mensagem = document.getElementById("mensagem");

    const codigo = campoPix.value.trim();

    if (!codigo) {
        mensagem.textContent = "Chave Pix não disponível.";
        return;
    }

    try {
        await navigator.clipboard.writeText(codigo);
        mensagem.textContent = "Chave Pix copiada com sucesso!";
    } catch (erro) {
        campoPix.focus();
        campoPix.select();

        const sucesso = document.execCommand("copy");

        mensagem.textContent = sucesso
            ? "Chave Pix copiada com sucesso!"
            : "Selecione a chave e copie manualmente.";
    }
}
