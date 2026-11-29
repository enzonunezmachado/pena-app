# Manifesto e Regras de Negócio — PENA v0.1

## 1. Princípios Imutáveis
1. **Velocidade de Entrada é P0:** Qualquer tela ou confirmação que atrase a digitação da tarefa deve ser sumariamente eliminada.
2. **Sem Culpa por Adiar:** Dias imprevisíveis acontecem. Adiar um item para amanhã deve ser tão fácil e natural quanto respirar.
3. **Maturidade Visual:** O design não usa confetes, mascotes nem gamificação infantil. Usa preto fosco, cinza carvão, acentos sutis em branco osso e âmbar/verde apenas para feedback de ação.
4. **Offline por Natureza:** A vida do usuário não depende de sinal 5G no metrô nem de servidores externos que podem sair do ar.

## 2. A Máquina de Estados do Item
Cada item (`ItemPena`) possui três estados essenciais:
* `PENDENTE`: Ativo para exibição no Briefing do dia (`dataAgendada <= hoje`).
* `CONCLUIDO`: Finalizado pelo usuário. Sai da vista ativa e vai para o histórico com timestamp de conclusão (`concluidoEm`).
* `ADIADO`: Jogado para frente. Atualiza a `dataAgendada` e incrementa o `adiamentosCount`.

### A Regra da "Lista Zumbi"
Para evitar que itens insignificantes sejam empurrados com a barriga por semanas:
* Quando `adiamentosCount >= 5`, o card ganha um indicador sutil avisando que a pendência foi adiada várias vezes, incentivando o usuário a decidir se deve resolver, agendar para uma data distante ou deletar.
