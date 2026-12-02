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

### Testar API e PostgreSQL pelo terminal (Windows)

Com o Docker Desktop aberto, execute na raiz do projeto:

```powershell
docker compose up -d
$env:DB_PASSWORD = (Get-Content .env -Raw | ConvertFrom-StringData).DB_PASSWORD
.\gradlew.bat bootRun
```

Em outro terminal PowerShell, execute `./scripts/smoke-test.ps1`. O script consulta a API pública de D&D, testa os endpoints de personagens e inventário, verifica os relacionamentos diretamente no PostgreSQL e remove os registros de teste ao terminar. A aplicação precisa estar acessível em `http://localhost:8080` e o Docker Compose deve estar ativo.

Para baixar a ficha de um personagem existente, execute `Invoke-WebRequest http://localhost:8080/api/characters/1/export -OutFile character-1.json`, substituindo `1` pelo ID desejado. O arquivo contém os dados do personagem e seu inventário salvo.

Para equipar ou desequipar um item do inventário, envie `PUT /api/characters/{characterId}/inventory-items/{itemId}/equipped` com `{"equipped":true}` ou `{"equipped":false}`. `quantity` continua sendo o total possuído; uma única unidade de cada item pode ficar em uso. Ao equipar uma arma sem mãos livres, as armas em uso são desequipadas; uma arma de duas mãos também desequipa o escudo. Tentar equipar escudo ou armadura acima dos limites retorna `409`.

O workflow em `.github/workflows/ci.yml` executa `gradlew build` em pushes e pull requests. Não há deploy automático.

Para o mini app do PDI, a API permite chamadas do Angular local em `http://localhost:4200` e `http://127.0.0.1:4200`. A configuração fica em `ApiCorsConfig` e se aplica apenas às rotas `/api/**`.
