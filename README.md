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

## Executar

Com Java 21 instalado, no Windows execute `gradlew.bat bootRun`; no Linux/macOS, `./gradlew bootRun`. O Gradle Wrapper baixa a versão do Gradle exigida pelo projeto.

O workflow em `.github/workflows/ci.yml` executa `gradlew build` em pushes e pull requests. Não há deploy automático.
