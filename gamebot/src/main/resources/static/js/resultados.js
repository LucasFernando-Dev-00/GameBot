
function formatarData(data) {
    return new Date(data).toLocaleDateString("pt-BR", {
        day: "2-digit",
        month: "2-digit",
        year: "numeric",
        timeZone: "America/Sao_Paulo"
    });
}

// Formata valores monetários recebidos em centavos.
function formatarMoeda(centavos) {
    return (centavos / 100).toLocaleString("pt-BR", {
        style: "currency",
        currency: "BRL"
    });
}

function exibirNumeros(elemento, numeros, classe) {
    elemento.innerHTML = numeros
        .map(numero => `
            <div class="${classe}">
                ${String(numero).padStart(2, "0")}
            </div>
        `)
        .join("");
}

function exibirResultadoAtual(resultado) {
    const data = document.getElementById("dataResultado");
    const numeros = document.getElementById("numerosSorteados");
    const status = document.getElementById("statusResultado");

    if (!resultado) {
        data.textContent = "Nenhum sorteio realizado";
        numeros.innerHTML = `
            <div class="numero">?</div>
            <div class="numero">?</div>
            <div class="numero">?</div>
            <div class="numero">?</div>
            <div class="numero">?</div>
        `;
        status.textContent = "Aguardando o próximo sorteio.";
        return;
    }

    data.textContent = formatarData(resultado.dataSorteio);

    exibirNumeros(numeros, resultado.numeros, "numero");

    status.textContent = "Resultado publicado!";
}

function exibirHistorico(resultados) {
    const historico = document.getElementById("historico");

    if (!resultados || resultados.length === 0) {
        historico.innerHTML = `
            <p class="vazio">
                Nenhum sorteio realizado ainda.
            </p>
        `;
        return;
    }

    historico.innerHTML = resultados.map(resultado => `
        <div class="sorteio">
            <p class="sorteio-data">
                ${formatarData(resultado.dataSorteio)}
            </p>

            <div class="numeros-historico">
                ${resultado.numeros.map(numero => `
                    <div class="numero-pequeno">
                        ${String(numero).padStart(2, "0")}
                    </div>
                `).join("")}
            </div>
        </div>
    `).join("");
}

// Atualiza o valor do pote.
async function carregarPote() {
    const valorPote = document.getElementById("valorPote");

    try {
        const resposta = await fetch("/api/publico/pote");

        if (!resposta.ok) {
            throw new Error("Não foi possível consultar o pote.");
        }

        const pote = await resposta.json();

        if (
            typeof pote.valorPoteCentavos !== "number" ||
            !Number.isFinite(pote.valorPoteCentavos) ||
            pote.valorPoteCentavos < 0
        ) {
            throw new Error("O valor recebido do pote é inválido.");
        }

        valorPote.textContent = formatarMoeda(
            pote.valorPoteCentavos
        );

    } catch (erro) {
        console.error("Erro ao carregar o pote:", erro);

        valorPote.textContent = "Indisponível";
    }
}

// Atualiza os resultados.
async function carregarResultados() {
    try {
        const resposta = await fetch("/api/publico/resultados");

        if (!resposta.ok) {
            throw new Error("Não foi possível carregar os resultados.");
        }

        const resultados = await resposta.json();

        exibirResultadoAtual(resultados[0] ?? null);
        exibirHistorico(resultados);

    } catch (erro) {
        console.error("Erro ao carregar resultados:", erro);

        document.getElementById("statusResultado").textContent =
            "Não foi possível carregar os resultados.";

        document.getElementById("historico").innerHTML = `
            <p class="vazio">
                Erro ao consultar os resultados.
            </p>
        `;
    }
}

// Carrega as duas informações ao abrir a página.
async function atualizarPagina() {
    await Promise.all([
        carregarResultados(),
        carregarPote()
    ]);
}

atualizarPagina();

// Atualiza automaticamente a cada 30 segundos.
setInterval(atualizarPagina, 30000);
