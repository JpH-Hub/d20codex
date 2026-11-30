# D20 Codex — Contexto do projeto

O D20 Codex é uma aplicação web para criação e gerenciamento de personagens e inventários de Dungeons & Dragons. O objetivo é reunir fichas e itens dos jogadores em um só lugar.

## Tecnologias e arquitetura

- **Back-end:** Java 21 e Spring Boot 4.2.0.
- **Banco de dados:** PostgreSQL.
- **Persistência:** Spring Data JPA.
- **Arquitetura:** API REST em camadas (`controller`, `service`, `repository` e `model`).
- **Integração externa planejada:** API pública de D&D 5e.
- **Front-end planejado:** Angular moderno com TypeScript, componentes, formulários e `HttpClient`, em um repositório separado com o BFF Node.
- **Build:** Gradle com Gradle Wrapper, conforme o projeto inicial.

O front-end será um mini app para o PDI: listar e criar personagens com validação. O Angular chamará o BFF Node, que encaminhará as operações ao Spring e poderá adaptar respostas e falhas para a tela. O Spring continuará responsável por regras de negócio, persistência e integração com a API pública de D&D. A comparação conceitual com o fluxo AngularJS da Ubots está em `docs/UBOTS_DEVELOPMENT_REFERENCE.md`.

As funcionalidades serão detalhadas e aprovadas nas respectivas especificações antes da implementação.
