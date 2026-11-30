
const formulario = document.getElementById("formPagamento");
const botao = document.getElementById("btnPagamento");
const mensagem = document.getElementById("mensagem");

formulario.addEventListener("submit", async function (event) {

    event.preventDefault();

    const dados = {
        nomeCliente: document.getElementById("nomeCliente").value.trim(),
        emailCliente: document.getElementById("emailCliente").value.trim()
    };

    botao.disabled = true;
    botao.textContent = "Processando...";
    mensagem.textContent = "Preparando seu pagamento...";
    mensagem.className = "";

    try {

        const resposta = await fetch("/api/pagamentos", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(dados)
        });

        const resultado = await resposta.json();

        if (!resposta.ok) {
            throw new Error(
                resultado.mensagem ||
                Object.values(resultado).join(" ") ||
                "Nao foi possivel iniciar o pagamento."
            );
        }

        if (!resultado.urlPagamento) {
            throw new Error("Link de pagamento indisponivel.");
        }

        mensagem.textContent = "Redirecionando para a Stripe...";
        mensagem.className = "sucesso";

        window.location.href = resultado.urlPagamento;

    } catch (erro) {

        mensagem.textContent = erro.message === "Failed to fetch"
            ? "Falha de conexao. Tente novamente."
            : erro.message;

        mensagem.className = "erro";

        botao.disabled = false;
        botao.textContent = "Ir para pagamento";
    }
});
