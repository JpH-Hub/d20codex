# D20 Codex — Mandatory Code and Architecture Conventions

These conventions apply to future implementation work. They do not authorize starting a SPEC or changing an approved requirement. Read `AGENTS.md` and the approved SPEC before writing code. If a convention conflicts with a requirement or an external contract, explain the conflict and obtain a decision before implementation.

## 1. Naming and language

- Use English for architecture and code identifiers: packages, classes, interfaces, methods, variables, parameters, fields, constants, API routes, database objects, tests, error messages, and commit messages.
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
