const inputApelido = document.getElementById("apelido");
const botoesEscolha = document.querySelectorAll(".choice-btn");
const msgErro = document.getElementById("mensagem-erro");
const painelResultado = document.getElementById("painel-resultado");
const tituloResultado = document.getElementById("titulo-resultado");
const resJogador = document.getElementById("res-jogador");
const resComputador = document.getElementById("res-computador");
const resPontosRodada = document.getElementById("res-pontos-rodada");
const resPontosTotal = document.getElementById("res-pontos-total");
const tabelaHistorico = document.getElementById("tabela-historico");
const btnAtualizar = document.getElementById("btn-atualizar");

const labelsResultado = {
    VITORIA: "Você venceu!",
    DERROTA: "Você perdeu!",
    EMPATE: "Empate!"
};

botoesEscolha.forEach((btn) => {
    btn.addEventListener("click", async () => {
        const apelido = inputApelido.value.trim();
        const escolha = btn.dataset.escolha;

        msgErro.classList.add("hidden");

        try {
            const params = new URLSearchParams();
            params.append("apelido", apelido);
            params.append("escolha", escolha);

            const response = await fetch("/api/jogar", {
                method: "POST",
                headers: { "Content-Type": "application/x-www-form-urlencoded" },
                body: params.toString()
            });

            const data = await response.json();

            if (!response.ok) {
                throw new Error(data.erro || "Erro ao processar rodada.");
            }

            exibirResultado(data);
            await carregarHistorico();
        } catch (err) {
            msgErro.textContent = err.message;
            msgErro.classList.remove("hidden");
        }
    });
});

function exibirResultado(data) {
    painelResultado.className = `result-panel ${data.resultado}`;
    tituloResultado.textContent = labelsResultado[data.resultado] || data.resultado;
    resJogador.textContent = data.jogadaJogador;
    resComputador.textContent = data.jogadaComputador;
    resPontosRodada.textContent = `+${data.pontosRodada}`;
    resPontosTotal.textContent = data.pontuacaoTotal;
    painelResultado.classList.remove("hidden");
}

async function carregarHistorico() {
    try {
        const response = await fetch("/api/historico");
        const lista = await response.json();

        if (!Array.isArray(lista) || lista.length === 0) {
            tabelaHistorico.innerHTML = '<tr><td colspan="5" class="empty">Nenhuma rodada registrada ainda.</td></tr>';
            return;
        }

        tabelaHistorico.innerHTML = lista.map((item) => `
            <tr>
                <td>${escapeHtml(item.apelido)}</td>
                <td>${item.jogadaJogador}</td>
                <td>${item.jogadaComputador}</td>
                <td><strong>${item.resultado}</strong></td>
                <td>+${item.pontosRodada} (Total: ${item.pontuacaoTotal})</td>
            </tr>
        `).join("");
    } catch (err) {
        console.error("Falha ao carregar historico:", err);
    }
}

function escapeHtml(text) {
    const div = document.createElement("div");
    div.textContent = text;
    return div.innerHTML;
}

btnAtualizar.addEventListener("click", carregarHistorico);
window.addEventListener("DOMContentLoaded", carregarHistorico);
