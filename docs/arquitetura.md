# Documentação de Arquitetura — Jokenpô Monolítico

Este documento descreve a organização técnica e os modelos conceituais implementados no sistema.

---

## 1. Visão Geral da Arquitetura

O projeto é um monólito em **Java 21** com servidor HTTP nativo (`HttpServer`), front-end em HTML5/CSS/JavaScript e banco de dados relacional **PostgreSQL**.

### Padrões de Projeto Adotados (GoF)
1. **Factory Method** (`JogadaFactory`, `JogadaClassicaFactory`): centraliza a criação e validação de instâncias das jogadas (Pedra, Papel, Tesoura).
2. **Facade** (`JogoFacade`): interface unificada que orquestra serviços de validação, fábrica de jogadas, estratégias de computador, cálculo de pontuação e persistência.
3. **Strategy**:
   - `EstrategiaComputador` (`JogadaAleatoriaStrategy`): define o comportamento de escolha de jogadas pelo bot.
   - `RegraPontuacaoStrategy` (`PontuacaoClassicaStrategy`): define as regras clássicas de pontuação e desempate.

---

## 2. Diagramas do Sistema

Os arquivos visuais originais estão disponíveis na pasta [`docs/diagramas/`](./diagramas/).

### Diagrama 1: Contêineres
- **Arquivo**: [`docs/diagramas/diagrama-conteiner.jpeg`](./diagramas/diagrama-conteiner.jpeg)
- **Descrição**: Apresenta a relação entre o Jogador, a Interface Web (UI), os módulos internos de aplicação e o banco PostgreSQL.

### Diagrama 2: Classes
- **Arquivo**: [`docs/diagramas/diagrama-classes.jpeg`](./diagramas/diagrama-classes.jpeg)
- **Descrição**: Modela as entidades principais: `Jogador`, `Partida`, `Rodada`, além dos enums `Jogada` e `ResultadoRodada`, e a classe de serviço `GerenciadorPartidas`.

### Diagrama 3: Casos de Uso
- **Arquivo**: [`docs/diagramas/diagrama-casos-de-uso.jpeg`](./diagramas/diagrama-casos-de-uso.jpeg)
- **Descrição**: Detalha os casos de uso:
  - `UC01`: Jogar Rodada (inclui validação de entrada, jogada do computador, cálculo de pontuação e registro em banco).
  - `UC06`: Consultar Placar e Histórico.

### Diagrama 4: Sequência
- **Arquivo**: [`docs/diagramas/diagrama-sequencia.jpeg`](./diagramas/diagrama-sequencia.jpeg)
- **Descrição**: Demonstra o fluxo temporal de execução de uma rodada desde a requisição na interface até a gravação no repositório.

### Diagrama 5: Comunicação
- **Arquivo**: [`docs/diagramas/diagrama-comunicacao.jpeg`](./diagramas/diagrama-comunicacao.jpeg)
- **Descrição**: Ilustra as interações entre os objetos `PartidaController`, `LogicaJogoService` e `PartidaRepository`.
