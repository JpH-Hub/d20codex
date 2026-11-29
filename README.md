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

As pastas estão vazias para você implementar as funcionalidades do escopo.

## Banco de dados

Crie um banco PostgreSQL chamado `d20codex`. A configuração padrão usa `jdbc:postgresql://localhost:5432/d20codex`, usuário `postgres` e senha vazia. Se necessário, configure as variáveis de ambiente `DB_URL`, `DB_USER` e `DB_PASSWORD`. O `ddl-auto=update` facilita o desenvolvimento local e deve ser revisto antes de usar dados importantes.

## Executar

Com Java 21 instalado, no Windows execute `gradlew.bat bootRun`; no Linux/macOS, `./gradlew bootRun`. O Gradle Wrapper baixa a versão do Gradle exigida pelo projeto.
