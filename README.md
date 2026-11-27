# Sistema de Jokenpô Monolítico

Aplicação web desenvolvida em **Java 21** para o clássico jogo Pedra, Papel e Tesoura (Jokenpô), com persistência em **PostgreSQL**, interface moderna e aplicação de padrões de projeto de software (GoF).

---

## Estrutura do Repositório

```text
├── database/
│   └── schema.sql                  # Script de criação de tabelas e índices PostgreSQL
├── docs/
│   ├── arquitetura.md              # Documentação detalhada dos componentes
│   └── diagramas/                  # Diagramas arquiteturais e UML (JPEG)
│       ├── diagrama-casos-de-uso.jpeg
│       ├── diagrama-classes.jpeg
│       ├── diagrama-comunicacao.jpeg
│       ├── diagrama-conteiner.jpeg
│       └── diagrama-sequencia.jpeg
├── src/
│   ├── main/
│   │   ├── java/com/jokenpo/       # Código-fonte Java (MVC + Padrões GoF)
│   │   └── resources/static/       # Interface web (HTML, CSS e JavaScript)
│   └── test/java/com/jokenpo/      # Testes unitários com JUnit 5
├── docker-compose.yml              # Orquestração do PostgreSQL e aplicação
├── Dockerfile                      # Imagem conteinerizada da aplicação
├── mvnw / mvnw.cmd                 # Maven Wrapper (execução sem instalação prévia)
├── pom.xml                         # Gerenciamento de dependências Maven
└── README.md                       # Guia de instalação e execução
```

---

## Padrões de Projeto (GoF)

1. **Factory Method** (`factory/JogadaFactory.java`, `factory/JogadaClassicaFactory.java`): criação desacoplada dos elementos do jogo.
2. **Facade** (`facade/JogoFacade.java`): orquestração centralizada de validação, rodadas, pontuação e repositório.
3. **Strategy** (`strategy/`):
   - `JogadaAleatoriaStrategy`: algoritmo de tomada de decisão do bot.
   - `PontuacaoClassicaStrategy`: cálculo e distribuição de pontos por rodada.

---

## Diagramas do Sistema

Os diagramas do projeto estão documentados em [`docs/arquitetura.md`](docs/arquitetura.md) e armazenados em [`docs/diagramas/`](docs/diagramas/):

| Diagrama | Arquivo |
|---|---|
| Contêiner (C4) | [`docs/diagramas/diagrama-conteiner.jpeg`](docs/diagramas/diagrama-conteiner.jpeg) |
| Classes | [`docs/diagramas/diagrama-classes.jpeg`](docs/diagramas/diagrama-classes.jpeg) |
| Casos de Uso | [`docs/diagramas/diagrama-casos-de-uso.jpeg`](docs/diagramas/diagrama-casos-de-uso.jpeg) |
| Sequência | [`docs/diagramas/diagrama-sequencia.jpeg`](docs/diagramas/diagrama-sequencia.jpeg) |
| Comunicação | [`docs/diagramas/diagrama-comunicacao.jpeg`](docs/diagramas/diagrama-comunicacao.jpeg) |

---

## Requisitos Prévios

- **Java JDK 21** ou superior
- **PostgreSQL 14+** (ou **Docker / Docker Compose**)
- **Maven 3.8+** (ou utilize o wrapper incluído: `./mvnw` no Linux/macOS ou `.\mvnw.cmd` no Windows)

---

## Como Executar

### Opção 1: Execução com Docker Compose (Recomendado)

Inicia o banco PostgreSQL e a aplicação simultaneamente:

```bash
docker compose up --build
```

Acesse no navegador: **http://localhost:8080**

---

### Opção 2: Banco com Docker e Aplicação Local via Maven

1. Suba apenas o banco PostgreSQL:
   ```bash
   docker compose up -d postgres-db
   ```

2. Compile e rode a aplicação:
   - No Windows (PowerShell/CMD):
     ```powershell
     .\mvnw.cmd compile exec:java
     ```
   - No Linux/macOS:
     ```bash
     ./mvnw compile exec:java
     ```

3. Acesse no navegador: **http://localhost:8080**

---

### Opção 3: PostgreSQL Instalado Localmente

1. Crie a base de dados no PostgreSQL:
   ```sql
   CREATE DATABASE jokenpo;
   ```

2. Execute o script de criação de tabelas:
   ```bash
   psql -U postgres -d jokenpo -f database/schema.sql
   ```

3. Configure as variáveis de ambiente caso necessário:
   - `DB_URL` (padrão: `jdbc:postgresql://localhost:5432/jokenpo`)
   - `DB_USER` (padrão: `postgres`)
   - `DB_PASSWORD` (padrão: `postgres`)
   - `PORT` (padrão: `8080`)

4. Inicie o servidor:
   ```bash
   .\mvnw.cmd compile exec:java
   ```

---

## Como Executar os Testes Unitários

Execute a suíte de testes com JUnit 5:

```bash
# Windows
.\mvnw.cmd test

# Linux/macOS
./mvnw test
```

---

## Endpoints da API HTTP

- `GET /` — Interface gráfica web (HTML, CSS e JS)
- `POST /api/jogar` — Executa uma rodada (`apelido` e `escolha`: PEDRA, PAPEL ou TESOURA)
- `GET /api/historico` — Retorna histórico consolidado de rodadas e pontuações em JSON

---

## Publicando no GitHub

Para subir este repositório para o seu perfil no GitHub:

1. Crie um novo repositório vazio no GitHub (ex.: `jokenpoADSVA4`).
2. No terminal da pasta do projeto, execute:

```bash
git remote add origin https://github.com/SEU_USUARIO/NOME_DO_REPOSITORIO.git
git branch -M main
git push -u origin main
```
