# SPEC-01 — Fundação técnica e CRUD de personagens

## 1. Identificação e status

- **Etapa:** SPEC-01.
- **Status:** CONCLUÍDA.

## 2. Objetivo

Permitir criar, listar, consultar, atualizar e excluir personagens persistidos no PostgreSQL por meio de uma API REST.

## 3. Contexto e dependências

- A SPEC-00 está concluída.
- O projeto contém Java 21, Spring Boot 4.2.0, Spring Web MVC, Spring Data JPA, Validation, driver PostgreSQL e Gradle Wrapper.
- `AGENTS.md` e `CONVENTIONS.md` regem a implementação.
- A integração externa começa na SPEC-02; inventário, exportação e telas pertencem às etapas seguintes.

## 4. Escopo

- Modelar e persistir os dados básicos de um personagem.
- Disponibilizar operações REST para criar, listar, consultar por identificador, atualizar e excluir personagens.
- Validar os dados recebidos e responder a entradas inválidas e personagens inexistentes.
- Testar os fluxos HTTP e as regras definidas nesta etapa.

## 5. Fora do escopo

- Usuários, autenticação e autorização.
- Consulta ou validação de raça e classe na API pública de D&D.
- Equipamentos, inventário, exportação da ficha e interface web.
- Cálculo de modificadores, pontos de vida e progressão de nível.
- Migrações de banco e configuração para produção.

## 6. Requisitos funcionais

### 6.1 Dados do personagem

Cada personagem contém `id`, `name`, `race`, `characterClass`, `level`, `strength`, `dexterity`, `constitution`, `intelligence`, `wisdom`, `charisma` e `createdAt`. O servidor gera `id` e `createdAt`. O cliente fornece os demais campos na criação e atualização.

### 6.2 Operações

| Operação | Método e rota | Entrada | Resultado de sucesso |
| --- | --- | --- | --- |
| Criar | `POST /api/characters` | Dados editáveis completos | `201 Created`, personagem criado e cabeçalho `Location` |
| Listar | `GET /api/characters` | Nenhuma | `200 OK`, lista de personagens; `[]` se vazia |
| Consultar | `GET /api/characters/{id}` | Identificador | `200 OK`, personagem encontrado |
| Atualizar | `PUT /api/characters/{id}` | Dados editáveis completos | `200 OK`, personagem atualizado |
| Excluir | `DELETE /api/characters/{id}` | Identificador | `204 No Content` |

As respostas de criação, consulta e atualização incluem todos os campos de 6.1. A listagem usa a mesma representação. `id` e `createdAt` permanecem inalterados na atualização. JSON é o formato das requisições e respostas com corpo.

### 6.3 Falhas

- Dados de criação ou atualização inválidos: `400 Bad Request`.
- Identificador malformado: `400 Bad Request`.
- Personagem inexistente na consulta, atualização ou exclusão: `404 Not Found`.
- O corpo de erro é um objeto JSON com `message` em inglês. Erros de validação incluem `fieldErrors`, um objeto que associa cada campo inválido à sua mensagem em inglês. Outros erros omitem `fieldErrors`. Nenhuma resposta expõe detalhes internos ou credenciais.

## 7. Requisitos técnicos

- Usar as camadas `controller`, `service`, `repository` e `model`, com fluxo Controller → Service → Repository.
- Usar entidade JPA `Character`, `CharacterRepository` e DTOs `record` de requisição e resposta. Controllers não expõem a entidade.
- Validar a requisição com Bean Validation e `@Valid`; centralizar erros HTTP em `GlobalExceptionHandler`.
- Usar injeção por construtor e transações de escrita no serviço; marcar leituras como `readOnly`.
- Manter nomes técnicos, rotas, mensagens de erro e testes em inglês, conforme `CONVENTIONS.md`.
- A dependência de testes `org.springframework.boot:spring-boot-starter-test` está aprovada para esta etapa. Não adicionar outras dependências nem alterar a configuração do banco sem aprovação.

## 8. Regras de negócio

- `name`, `race` e `characterClass` são obrigatórios e não podem conter apenas espaços.
- `level` e os seis atributos são números inteiros de 1 a 20, inclusive.
- O servidor define `createdAt` na criação; atualizar preserva essa data.
- A atualização substitui todos os campos editáveis; a ausência de campo obrigatório é inválida.
- Excluir um personagem inexistente retorna `404`.
- Dois personagens podem ter o mesmo `name`.

## 9. Critérios de aceite

- [x] Criar um personagem válido retorna `201`, `Location`, `id` e `createdAt` gerados pelo servidor.
- [x] Listar funciona com zero ou mais personagens.
- [x] Consultar retorna o personagem pelo identificador.
- [x] Atualizar os campos editáveis preserva `id` e `createdAt`.
- [x] Excluir remove o personagem; uma consulta posterior retorna `404`.
- [x] Campos obrigatórios vazios e números fora de 1 a 20 retornam `400`.
- [x] Consulta, atualização e exclusão de identificador inexistente retornam `404`.
- [x] Controllers usam DTOs e delegam a lógica ao Service.
- [x] Testes da etapa passam e o build é executado com Java 21.
- [x] O responsável pelo projeto aprova a implementação antes de marcar a SPEC como CONCLUÍDA.

## 10. Estratégia de testes

- Testar campos obrigatórios e limites 1 e 20, incluindo valores fora dos limites.
- Testar criação, listagem vazia e preenchida, consulta, atualização, exclusão e casos de `404`.
- Verificar que `id` e `createdAt` permanecem estáveis na atualização.
- Executar o build com Gradle Wrapper e Java 21, usando a dependência de testes aprovada.

## 11. Decisões registradas

1. `id` usa `Long` gerado pelo banco. As rotas e os status HTTP seguem a tabela 6.2.
2. `race` e `characterClass` são textos livres nesta etapa; a validação externa pertence à SPEC-02.
3. O corpo de erro segue o formato da seção 6.3.
4. A dependência de testes `org.springframework.boot:spring-boot-starter-test` está aprovada.
5. A ordem da listagem não é garantida nesta etapa.
6. A exclusão de personagem com inventário será definida na SPEC-03, sem antecipar essa implementação.

## 12. Histórico de alterações

| Data | Alteração |
| --- | --- |
| 2026-11-29 | Estrutura inicial criada. |
| 2026-11-29 | Requisitos e critérios do CRUD propostos para revisão após a aprovação da SPEC-00. |
| 2026-11-29 | Especificação aprovada pelo responsável pelo projeto; decisões técnicas ainda pendentes antes da implementação. |
| 2026-11-29 | Decisões técnicas aprovadas; contrato de erros, dependência de testes e limites de escopo registrados. |
| 2026-11-29 | Implementação iniciada na branch `feature/spec-01-character-crud` após aprovação do plano. |
| 2026-11-30 | Conversão da listagem para DTOs simplificada com laço explícito, sem alterar o contrato da API. |
| 2026-11-30 | Implementação revisada e aprovada pelo responsável pelo projeto; critérios de aceite confirmados e SPEC-01 marcada como CONCLUÍDA. |
| 2026-12-01 | Correção de validação: textos acima de 255 caracteres passam a retornar `400` com `fieldErrors` antes de chegar ao PostgreSQL. |
