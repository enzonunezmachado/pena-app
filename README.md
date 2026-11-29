# PENA 🪶

> **O aplicativo de quem está na correria e precisa de clareza, não de burocracia.**

O **PENA** é um aplicativo Android nativo, offline-first e ultraleve, desenhado especificamente para quem vive uma rotina de alta intensidade corporativa e acadêmica.

---

## A Filosofia

A maioria dos aplicativos de tarefas falha pelo mesmo motivo: **exigem que você pare a sua vida para alimentar formulários.**

Quando você está no elevador do escritório, comendo algo às pressas, com a mochila nas costas e compromissos urgentes da firma e da faculdade caindo sobre a sua cabeça, você não tem tempo para selecionar categorias, escolher tags, definir datas e cadastrar 28 campos.

O **PENA** divide a rotina em dois momentos sagrados:

1. **A Captura Relâmpago (3 segundos):** O app abre com o cursor piscando e o teclado do Android na tela. Você digita qualquer pendência em linha única (*"Reunião 14h auditório"*, *"Pagar boleto 320"*, *"Tel do fornecedor 9988-7766"*), aperta Enter e guarda o celular no bolso. Zero campos obrigatórios.
2. **O Briefing Matinal (3 minutos):** Ao acordar ou no café da manhã, você vê as pendências daquele dia e toma decisões com uma mão só:
   * **Arrastar para a Direita:** Concluído. Registra data e hora exatas no histórico.
   * **Arrastar para a Esquerda:** Deixar para amanhã. Sem culpa, sem alertas vermelhos agressivos de atraso. O item reaparece suavemente no próximo briefing.
   * **Toque no Card:** Reagendar para uma data específica ou marcar para repetir diariamente.

---

## Arquitetura Técnica

* **Linguagem & UI:** Kotlin 2.1.0 + Jetpack Compose + Material 3 (Design System sóbrio, dark mode de alto contraste e foco visual).
* **Persistência:** Room Database v1 (SQLite nativo, 100% offline, zero telemetria, zero nuvem proprietária).
* **Target SDK:** Android 15 (API 35), Min SDK: Android 8.0 (API 26).
* **Licença & Soberania:** Dados locais do usuário sob controle absoluto no dispositivo.

---

## Estrutura do Projeto

```
pena-app/
├── app/
│   └── src/main/java/com/pena/app/
│       ├── MainActivity.kt        # Entrada direta acionando teclado
│       ├── data/                  # Entidade Room única e DAO
│       │   ├── ItemPena.kt
│       │   ├── PenaDao.kt
│       │   └── PenaDatabase.kt
│       └── ui/                    # Telas e Design System Compose
│           ├── PenaScreen.kt      # Captura e Briefing com SwipeToDismiss
│           ├── PenaViewModel.kt   # Estado e ações reativas
│           └── theme/             # Tema escuro sóbrio inspirado na pena
├── docs/                          # Manifesto e regras de produto
└── build.gradle.kts               # Configuração Gradle limpa
```
