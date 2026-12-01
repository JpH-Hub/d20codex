# D20 Codex

Projeto inicial em Java 21, Spring Boot 4.2.0 e Gradle.

Para retomar o trabalho em outro dispositivo, leia [`docs/HANDOFF.md`](docs/HANDOFF.md) na branch `docs/spec-foundation`.

Antes de implementar qualquer SPEC, leia [`AGENTS.md`](AGENTS.md) e [`CONVENTIONS.md`](CONVENTIONS.md).

## Estrutura

- `controller/`: endpoints HTTP (Controller do MVC).
- `model/`: entidades e regras do domínio (Model do MVC).
- `service/`: lógica da aplicação.
- `repository/`: acesso ao PostgreSQL com Spring Data JPA.
- `src/main/resources/static/`: arquivos HTML, CSS e JavaScript do front-end (View do MVC).

O CRUD de personagens está implementado. Integração com a API pública, inventário e exportação seguem as respectivas SPECs.

## Banco de dados

Para iniciar um PostgreSQL local com Docker Compose, copie `.env.example` para `.env`, defina uma senha de desenvolvimento e execute `docker compose up -d`. O volume `postgres_data` preserva os dados entre reinicializações. Configure `DB_PASSWORD` no ambiente onde o Spring será executado com a mesma senha do arquivo `.env`.

A configuração padrão usa `jdbc:postgresql://localhost:5432/d20codex` e usuário `postgres`. Se necessário, ajuste `DB_URL` e `DB_USER`. O `ddl-auto=update` facilita o desenvolvimento local e deve ser revisto antes de usar dados importantes.

## Start on another machine

Install a **Java 21 JDK**, **Git**, and **Docker with Compose** first. Start Docker Desktop on Windows or the Docker service on Ubuntu. The Gradle Wrapper is included; a separate Gradle installation is not required. The catalog endpoints also need internet access to the public D&D API.

Clone the repository and create a local `.env` file from `.env.example`. Set a development password in `.env` and use the **same password** as `DB_PASSWORD` when starting Spring. Never commit `.env`.

### Windows (PowerShell)

```powershell
git clone https://github.com/JpH-Hub/d20codex.git
cd d20codex
Copy-Item .env.example .env
# Edit DB_PASSWORD in .env before continuing.
docker compose up -d
$env:DB_PASSWORD = (Get-Content .env -Raw | ConvertFrom-StringData).DB_PASSWORD
.\gradlew.bat bootRun
```

### Ubuntu (Bash)

```bash
git clone https://github.com/JpH-Hub/d20codex.git
cd d20codex
cp .env.example .env
# Edit DB_PASSWORD in .env before continuing.
docker compose up -d
set -a
. ./.env
set +a
bash ./gradlew bootRun
```

Wait for Spring to start on `http://localhost:8080`, then open `http://localhost:8080/api/characters` in a browser or API client. An empty `[]` is a successful response on a new database. Keep this terminal running while making requests. Use [the complete cURL request guide](docs/API_CURL_GUIDE.md) for the presentation. On Windows, `./scripts/smoke-test.ps1` checks the HTTP routes and PostgreSQL and removes its test characters afterward.

The Docker volume preserves database rows between restarts, so newly created IDs are **not guaranteed to start at 1**. To stop the application, press Ctrl+C in its terminal. To stop PostgreSQL without deleting its data, run `docker compose down`.

Para equipar ou desequipar um item do inventário, envie `PUT /api/characters/{characterId}/inventory-items/{itemId}/equipped` com `{"equipped":true}` ou `{"equipped":false}`. `quantity` continua sendo o total possuído; uma única unidade de cada item pode ficar em uso. Ao equipar uma arma sem mãos livres, as armas em uso são desequipadas; uma arma de duas mãos também desequipa o escudo. Tentar equipar escudo ou armadura acima dos limites retorna `409`.

O workflow em `.github/workflows/ci.yml` executa `gradlew build` em pushes e pull requests. Não há deploy automático.
