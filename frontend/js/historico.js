const estado = document.getElementById("estado");
const TIPOS = { INDISCIPLINA: "Indisciplina", AGRESSAO: "Agressão", ATRASO: "Atraso",
    FALTA: "Falta", DANO_MATERIAL: "Dano material", OUTRO: "Outro" };
const GRAVIDADES = { LEVE: "Leve", MODERADA: "Moderada", GRAVE: "Grave" };
const PAPEIS = { AUTOR: "Autor", VITIMA: "Vítima", OUTRO: "Outro" };

(async () => {
    const id = new URLSearchParams(window.location.search).get("aluno");

    if (!/^\d+$/.test(id ?? "")) {
        estado.textContent = "Escolha um aluno na lista de alunos.";
        return;
    }

    try {
        const ocorrencias = await consultar(`/ocorrencias/aluno/${id}`);
        const aluno = await consultar(`/alunos/${id}`);
        document.getElementById("titulo").textContent = `Histórico de ${aluno.nome}`;

        if (!ocorrencias.length) {
            estado.textContent = "Este aluno não tem ocorrências.";
            return;
        }

        estado.textContent = "";
        criarTabela({
            contentor: document.getElementById("historico"),
            titulo: "Ocorrências",
            colunas: [
                { chave: "data", rotulo: "Data e hora" },
                { chave: "tipo", rotulo: "Tipo" },
                { chave: "gravidade", rotulo: "Gravidade" },
                { chave: "papel", rotulo: "Papel" },
                { chave: "local", rotulo: "Local" },
                { chave: "descricao", rotulo: "Descrição" }
            ],
            linhas: ocorrencias.map(o => ({
                ...o,
                data: new Date(o.dataHora).toLocaleString("pt-PT",
                    { dateStyle: "short", timeStyle: "short" }),
                tipo: TIPOS[o.tipo],
                gravidade: GRAVIDADES[o.gravidade],
                papel: PAPEIS[o.papel]
            })),
            filtros: ["gravidade", "papel"]
        });
    } catch (erro) {
        if (erro.status === 401) {
            window.location.href = "/login.html";
        } else {
            estado.textContent = erro.message;
        }
    }
})();
