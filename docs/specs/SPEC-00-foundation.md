# SPEC-00 — Organização inicial e documentação

## 1. Identificação e status

- **Projeto:** D20 Codex.
- **Etapa:** SPEC-00.
- **Status:** EM REVISÃO.

## 2. Objetivo

Preparar o repositório para desenvolvimento orientado por especificações. Esta etapa organiza a documentação, registra regras de desenvolvimento e planeja as próximas etapas, sem implementar funcionalidades.

## 3. Contexto e dependências

O projeto inicial já contém Java 21, Spring Boot 4.2.0, Gradle, Spring Web, Spring Data JPA, Validation e driver PostgreSQL. A versão 4.2.0 foi confirmada pelo responsável pelo projeto. A SPEC-00 não depende da implementação de outras etapas.

## 4. Escopo

- Inspecionar o estado inicial do projeto e do Git.
- Criar um repositório Git local e a branch `docs/spec-foundation`.
- Criar `AGENTS.md`, `docs/PROJECT.md`, `docs/ROADMAP.md` e esta SPEC.
- Criar a estrutura das SPEC-01 a SPEC-05 com status PENDENTE e somente os objetivos iniciais.
- Apresentar as alterações para revisão.

## 5. Fora do escopo

Implementação de funcionalidades, entidades JPA, Controllers, Services, Repositories, endpoints, integração externa, alterações de dependências, configuração do Spring Boot ou banco de dados. Commits, merges e pushes também ficam fora desta etapa até autorização explícita.

## 6. Requisitos funcionais

Não há requisitos funcionais da aplicação nesta etapa. Os documentos devem identificar o projeto, o roadmap e o propósito de cada SPEC futura.

## 7. Requisitos técnicos

- Preservar o código e as configurações existentes.
- Manter Java 21, Spring Boot 4.2.0 e Gradle na documentação.
- Usar os status PENDENTE, EM REVISÃO, APROVADA, EM IMPLEMENTAÇÃO ou CONCLUÍDA.
- Trabalhar em uma branch de documentação, sem commits, merges ou pushes sem autorização.

## 8. Regras de negócio

Nenhuma regra de negócio será implementada nesta etapa.

## 9. Critérios de aceite

- [x] Estado inicial do projeto e do Git inspecionado.
- [x] Repositório Git local e branch `docs/spec-foundation` criados.
- [x] `AGENTS.md` criado com as regras permanentes.
- [x] `docs/PROJECT.md` documentado.
- [x] `docs/ROADMAP.md` documentado.
- [x] SPEC-00 registrada.
- [x] Estrutura das próximas especificações criada.
- [x] Nenhum código-fonte da aplicação modificado.
- [ ] Alterações revisadas e aprovadas pelo responsável pelo projeto.

## 10. Estratégia de testes

Conferir a existência dos documentos, seus status e a branch atual. Comparar `main` com `docs/spec-foundation` para verificar que a etapa adicionou somente documentação. Não há testes de aplicação nesta etapa.

## 11. Decisões pendentes

- Aprovação da documentação desta etapa.
- Aprovar a conclusão da SPEC-00 antes de alterar seu status para CONCLUÍDA.

## 12. Histórico de alterações

| Data | Alteração |
| --- | --- |
| 2026-11-29 | SPEC-00 criada para revisão, mantendo Spring Boot 4.2.0. |
| 2026-11-29 | Regras de dependências entre SPECs, base de branches, aprovação de conclusão, reporte de testes e diff, e limite de arquivos no escopo adicionadas ao `AGENTS.md`; build com Gradle Wrapper executado com sucesso. |
| 2026-11-29 | Após autorização, commit inicial do projeto criado e branch `main` estabelecida nesse commit; documentação mantida na branch `docs/spec-foundation`. |
| 2026-11-29 | Acesso SSH ao GitHub confirmado e branches `main` e `docs/spec-foundation` publicadas; resumo de passagem de contexto adicionado em `docs/HANDOFF.md` para continuidade em outro dispositivo. |
| 2026-11-29 | Regras de autoria dos commits pelo aluno, sem coautoria de IA, e de nomenclatura técnica e commits em inglês adicionadas ao `AGENTS.md`. |
| 2026-11-29 | `CONVENTIONS.md` criado com as diretrizes de arquitetura e código fornecidas pelo aluno, adaptadas para nomenclatura inteiramente em inglês conforme esclarecimento posterior. |
