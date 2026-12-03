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

A configuração padrão usa `jdbc:postgresql://localhost:5432/d20codex` e usuário `postgres`. Se necessário, ajuste `DB_URL` e `DB_USER`. O `ddl-auto=update` facilita o desenvolvimento local e deve ser revisto antes de usar dados importantes. Ele não remove colunas: bancos criados antes de 2026-12-02 precisam da migração descrita em [`docs/migrations/`](docs/migrations/README.md) antes de iniciar a versão atual.

## Iniciar em outra máquina

Instale antes o **JDK 21**, o **Git** e o **Docker com Compose**. Inicie o Docker Desktop no Windows ou o serviço do Docker no Ubuntu. O Gradle Wrapper já está no projeto; não é preciso instalar o Gradle separadamente. As rotas do catálogo também precisam de acesso à internet para consultar a API pública de D&D.

Clone o repositório e crie o arquivo local `.env` a partir de `.env.example`. Defina uma senha de desenvolvimento no `.env` e use a **mesma senha** em `DB_PASSWORD` ao iniciar o Spring. Não inclua o `.env` em commits.

### Windows (PowerShell)

```powershell
git clone https://github.com/JpH-Hub/d20codex.git
cd d20codex
Copy-Item .env.example .env
# Edite DB_PASSWORD no arquivo .env antes de continuar.
docker compose up -d
$env:DB_PASSWORD = (Get-Content .env -Raw | ConvertFrom-StringData).DB_PASSWORD
.\gradlew.bat bootRun
```

### Ubuntu (Bash)

```bash
git clone https://github.com/JpH-Hub/d20codex.git
cd d20codex
cp .env.example .env
# Edite DB_PASSWORD no arquivo .env antes de continuar.
docker compose up -d
set -a
. ./.env
set +a
bash ./gradlew bootRun
```

Aguarde o Spring iniciar em `http://localhost:8080` e abra `http://localhost:8080/api/characters` no navegador ou em um cliente de API. Em um banco novo, a resposta `[]` significa que a aplicação está funcionando e ainda não há personagens. Mantenha esse terminal aberto enquanto testa as requisições. Use o [guia completo de comandos cURL](docs/API_CURL_GUIDE.md) na apresentação. No Windows, `./scripts/smoke-test.ps1` verifica as rotas HTTP e o PostgreSQL e remove os personagens de teste ao terminar.

O volume do Docker preserva os registros do banco entre reinicializações; por isso, os novos IDs **não começam necessariamente em 1**. Para parar a aplicação, pressione Ctrl+C no terminal dela. Para parar o PostgreSQL sem apagar os dados, execute `docker compose down`.

Para equipar ou desequipar um item do inventário, envie `PUT /api/characters/{characterId}/inventory-items/{itemId}/equipped` com `{"equipped":true}` ou `{"equipped":false}`. O inventário não tem quantidade: cada personagem tem no máximo uma entrada por equipamento, guardada ou equipada, e adicionar o mesmo equipamento de novo retorna `409`. Ao equipar uma arma sem mãos livres, as armas em uso são desequipadas; uma arma de duas mãos também desequipa o escudo. Ao equipar uma armadura, a armadura em uso é desequipada automaticamente. Tentar equipar um segundo escudo retorna `409` com `Only one shield can be equipped`; equipar escudo sem mão livre retorna `409` com `Not enough free hands to equip {nome}`.

O workflow em `.github/workflows/ci.yml` executa `gradlew build` em pushes e pull requests. Não há deploy automático.

Para o mini app do PDI, a API permite chamadas do Angular local em `http://localhost:4200` e `http://127.0.0.1:4200`. A configuração fica em `ApiCorsConfig` e se aplica apenas às rotas `/api/**`.
