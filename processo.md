## Eventos do Scrum adaptados a sprints de 4 dias

Baseado no Scrum Guide 2020, secção «Scrum Events». O Guia define limites máximos para uma Sprint de um mês. As nossas sprints têm 4 dias, por isso reduzimos as durações em proporção.

| Evento | Propósito | Participantes | Duração máxima no Guia (sprint de 1 mês) | Duração escolhida | O que sai do evento |
|---|---|---|---|---|---|

| **A Sprint** | Contentor dos outros eventos; período em que se transforma a ideia em valor | Toda a equipa Scrum | 1 mês | 4 dias | Incremento utilizável |

| **Planeamento da Sprint** | Definir porque a sprint tem valor, o que se vai fazer e como | Toda a equipa Scrum | 8 horas | 1 hora, no primeiro dia | Objectivo da Sprint, issues escolhidas e plano para as entregar |

| **Reunião diária** | Verificar o progresso para o Objectivo da Sprint e ajustar o plano | Developers (o SM e o PO participam se trabalham em issues) | 15 minutos | Escrita, 3 linhas por membro, máx. 15 minutos | Plano do dia actualizado e impedimentos visíveis |
| **Revisão da Sprint** | Mostrar o que foi feito e decidir o que adaptar | Equipa Scrum e quem representa o coordenador | 4 horas | 30 minutos, no último dia | Lista do produto ajustada |
| **Retrospectiva da Sprint** | Planear melhorias na qualidade e eficácia | Toda a equipa Scrum | 3 horas | 30 minutos, no último dia, depois da revisão | Acções de melhoria para a sprint seguinte |

**Justificação**

- **Durações:** reduzimos cada limite em proporção ao tamanho da sprint (4 dias contra cerca de 30). Mantivemos mínimos práticos de 30 a 60 minutos, porque abaixo disso não se consegue conversar a sério sobre o trabalho.
- **Reunião diária escrita:** como cada membro tem horários diferentes e a sprint é curta, a reunião é escrita no ficheiro da sprint. Mantém o propósito do Guia: o plano para as próximas 24 horas. Fica o registo para a retrospectiva.
- **Dia 1:** o planeamento ocupa o lugar da reunião diária.
- **Dia 4:** a revisão e a retrospectiva acontecem no mesmo dia, nessa ordem, porque a retrospectiva usa o que se aprendeu na revisão.
- **Registo:** cada evento é registado por PR no dia em que acontece, para haver evidência no repositório.

## Regras do quadro

Baseado no Kanban Guide for Scrum Teams. O quadro do grupo está no GitHub Projects: [https://github.com/users/PollyWanassi/projects/5].

### As três práticas do Kanban no nosso quadro

1. **Definir e visualizar o fluxo de trabalho.** O fluxo do grupo é o conjunto de colunas abaixo. Todas as issues da sprint aparecem no quadro, e ninguém trabalha em algo que não esteja lá.
2. **Gerir activamente os itens em curso.** Seguimos a idade dos itens, desbloqueamos os parados e respeitamos o limite de WIP. Na reunião diária olhamos primeiro para o item mais antigo.
3. **Melhorar o fluxo.** Na retrospectiva usamos as medidas de fluxo (WIP, débito, idade e tempo de ciclo) para decidir uma melhoria concreta.

### Colunas

| Coluna | O que significa estar nela |
|---|---|
| **Todo** | Escolhida no planeamento da sprint, ninguém começou |
| **Em curso** (limite de WIP: 4) | Alguém está a trabalhar nela, com branch criado |
| **Em revisão** | Pull request aberto, à espera de revisão por outro membro |
| **Concluído** | PR aprovado e integrado em `main`, critérios de aceitação cumpridos e Definição de Pronto verificada |

![Quadro](imagens/Captura%20de%20ecrã%202026-12-20%20194245.png)

### Limite de WIP

O limite da coluna «Em curso» é de **4 itens, um por pessoa**. Justificação:

- Cada pessoa termina o que começou antes de pegar noutra issue, o que reduz o tempo de ciclo.
- Com sprints de 4 dias, uma issue começada e não terminada não deixa tempo para a rever.
- Quem fica bloqueado pede ajuda ou revê o PR de um colega, em vez de abrir uma issue nova.
- Se o limite for atingido, ninguém puxa mais trabalho até uma issue passar para «Em revisão».