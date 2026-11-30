# D20 Codex — Mandatory Code and Architecture Conventions

These conventions apply to future implementation work. They do not authorize starting a SPEC or changing an approved requirement. Read `AGENTS.md` and the approved SPEC before writing code. If a convention conflicts with a requirement or an external contract, explain the conflict and obtain a decision before implementation.

## 1. Naming and language

- Use English for architecture and code identifiers: packages, classes, interfaces, methods, variables, parameters, fields, constants, API routes, database objects, tests, and error messages. Commit messages follow section 7.
- Use complete, descriptive names. Avoid informal abbreviations such as `char`, `qty`, `equip`, `desc`, `req`, or `res`. Established technical acronyms and names required by frameworks or external contracts may be retained, such as `DTO`, `API`, `id`, and `JpaRepository`.
- Prefer names such as `character`, `quantity`, `equipment`, `description`, `category`, `request`, `response`, `CharacterRepository`, and `findCharacterById`.
- Boolean fields and methods must express a clear state or question, such as `equipped`, `isEquipped()`, or `existsByExternalId()`.
- Methods must begin with a verb that states their action, such as `createCharacter`, `findAllCharacters`, `addInventoryItem`, or `toggleEquippedState`.

## 2. Layer responsibilities

Keep dependencies directed from Controller to Service to Repository for database operations. The Model represents domain state and relationships; it must not depend on Controllers, Services, Repositories, or HTTP clients.

### Controller

- Never inject or call a Repository directly. Delegate application operations to a Service.
- Keep business rules, domain validation branches, calculations, and complex mapping out of Controllers.
- Receive HTTP requests, validate request shape with `@Valid`, call the Service, and return the appropriate HTTP status and response DTO.
- Never accept or return a JPA `@Entity` in an endpoint. Use request and response DTOs.

### Service

- Put domain rules and orchestration in Services, including inventory quantity changes and decisions about local equipment versus the external API.
- Map between request DTOs, entities, and response DTOs in the Service or in a dedicated Mapper called by the Service, never in a Controller.
- Use `@Transactional` on methods that write data or coordinate multiple database operations. Use `@Transactional(readOnly = true)` for read-only service methods.
- Throw specific exceptions from an `exception` package for missing resources or violated rules, such as `ResourceNotFoundException` and `BusinessRuleException`. Do not return `null` to signal absence.

### Repository

- Keep `JpaRepository` interfaces limited to data access through query methods or `@Query`. Do not put business rules in repository default methods.
- Use `Optional<Entity>` for custom lookups by identifier or another unique field. Follow the inherited Spring Data signature when overriding is unnecessary.

### Model

- JPA entities hold domain state and relationships. Do not inject Services, Repositories, or HTTP clients into them.
- Keep fields `private`. Avoid unnecessary setters for immutable fields such as `id` and `createdAt`.

## 3. DTOs and validation

- Implement request, response, and external-integration DTOs as Java `record` types.
- Put input constraints such as `@NotBlank`, `@NotNull`, `@Min`, and `@Max` on request DTO components. Keep entities focused on persistence mapping.

## 4. Errors and control flow

- Centralize HTTP exception handling in `GlobalExceptionHandler` with `@RestControllerAdvice`. Do not use generic `try-catch` blocks in Controllers.
- Never swallow an exception or use an empty `catch` block or only `printStackTrace()`. If an external API call fails, log useful context and throw a specific exception such as `ExternalIntegrationException`.
- Do not call `Optional.get()` without a presence check. Prefer `orElseThrow(() -> new ResourceNotFoundException(...))`.

## 5. Readability and dependency injection

- Keep methods focused on one responsibility. If a Service method grows beyond roughly 25–30 lines or contains several indentation levels, extract cohesive private methods with descriptive names.
- Declare fixed business-rule values as descriptively named `private static final` constants instead of repeating magic numbers or strings.
- Use constructor injection. Do not use `@Autowired` on fields. Use Lombok's `@RequiredArgsConstructor` only if Lombok has been separately approved as a dependency.
- Write comments only to explain why a decision or external constraint exists, not to restate what the code already says.

## 6. Uso Obrigatório de Skills e Eficiência no Desenvolvimento

### Caveman — Comunicação e economia de tokens

- Use a skill Caveman como padrão de comunicação durante todo o desenvolvimento.
- Responda de forma objetiva, concisa e tecnicamente precisa. Elimine introduções, repetições e explicações desnecessárias.
- Não reproduza código já implementado nos arquivos. Resuma alterações, testes executados e problemas encontrados.
- Forneça explicações detalhadas quando solicitadas ou tecnicamente necessárias.
- Preserve a clareza de alertas, erros e decisões arquiteturais importantes.

### Ponytail — Simplicidade e eficiência de código

- Use a skill Ponytail em todas as tarefas de desenvolvimento, implementação, refatoração e revisão de código.
- Antes de implementar, avalie a alternativa mais simples, legível e sustentável que satisfaça integralmente os requisitos.
- Evite overengineering, complexidade desnecessária, soluções genéricas para problemas específicos e otimizações prematuras. Siga KISS e YAGNI.
- Não crie abstrações, interfaces, classes, métodos ou camadas sem necessidade concreta. Não implemente funcionalidades não solicitadas.
- Reutilize componentes existentes quando apropriado. Não adicione dependências externas quando os recursos existentes forem suficientes.
- Simplicidade não dispensa organização, validações, testes ou tratamento de erros.

### Hierarquia e compatibilidade

- As diretrizes arquiteturais e de nomenclatura deste documento prevalecem sobre as instruções das skills.
- Caveman orienta a concisão da comunicação; Ponytail orienta a simplicidade das soluções e do código. Use ambas conjuntamente por padrão, sem nova solicitação a cada tarefa.
- Economia de tokens e redução de complexidade nunca comprometem segurança, legibilidade, manutenibilidade, arquitetura ou regras de negócio.
- A proibição de abreviações em identificadores permanece obrigatória. Ponytail não justifica ignorar a arquitetura do projeto.
- Invoque as skills pelos mecanismos suportados pelo Codex; mencioná-las neste documento não garante ativação automática. Em nova sessão, carregue Caveman e Ponytail antes de iniciar o desenvolvimento.

## 7. Mensagens de commit

- Use o formato `tipo(escopo): descrição`.
- Use um tipo que represente a mudança, como `feat`, `fix`, `refactor`, `test`, `docs` ou `chore`.
- Indique no escopo a parte afetada do projeto, com um nome curto e claro.
- Escreva a descrição em português, explicando objetivamente o que foi feito.
- Exemplo: `feat(characters): adiciona CRUD de personagens`.
