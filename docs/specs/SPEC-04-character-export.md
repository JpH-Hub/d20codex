# SPEC-04 — Exportação de fichas em JSON

## 1. Identificação e status

- **Etapa:** SPEC-04.
- **Status:** CONCLUÍDA.

## 2. Objetivo

Permitir o download da ficha atual de um personagem e de seu inventário em um único arquivo JSON.

## 3. Contexto e dependências

- A SPEC-01 fornece o personagem e o contrato de erros HTTP.
- A SPEC-03 fornece os itens do inventário e os equipamentos persistidos.
- As SPEC-01, SPEC-02 e SPEC-03 estão concluídas.
- O escopo acadêmico prevê exportar nome, raça, classe, nível, atributos e inventário com o estado dos equipamentos. A quantidade foi removida do inventário em 2026-12-02.

## 4. Escopo

- Criar um endpoint de download para um personagem identificado por `id`.
- Montar o JSON com os dados atuais do personagem e de seus itens de inventário salvos no PostgreSQL.
- Retornar o arquivo como anexo com nome estável.
- Testar conteúdo, cabeçalhos e casos de erro.

## 5. Fora do escopo

- Exportação em XML, PDF ou outros formatos; importação de arquivos.
- Exportação de vários personagens, histórico de fichas ou geração de arquivos persistidos no servidor.
- Nova consulta à API pública de D&D durante a exportação.
- Botão no Angular nesta etapa. A inclusão do botão de exportação será avaliada na revisão da SPEC-05, que atualmente exclui exportação.

## 6. Requisitos funcionais

### 6.1 Download

`GET /api/characters/{id}/export` retorna `200 OK` com `Content-Type: application/json` e `Content-Disposition: attachment; filename="character-{id}.json"`. O corpo é uma única representação JSON da ficha. O download deve poder ser iniciado diretamente por um cliente HTTP; a interface virá em etapa posterior.

### 6.2 Conteúdo

O objeto raiz inclui `id`, `name`, `race`, `characterClass`, `level`, `strength`, `dexterity`, `constitution`, `intelligence`, `wisdom`, `charisma`, `createdAt` e `inventory`.

`inventory` é uma lista. Cada item inclui `id`, `equipment` e `equipped`; não há `quantity`. O objeto `equipment` inclui `id`, `externalId`, `name` e `category`, conforme os dados persistidos na SPEC-03. `category` pode ser `null` quando a origem não informar a categoria. O formato de `createdAt` é ISO 8601. A ordem dos itens da lista não é contratual.

Para um personagem sem itens, `inventory` é `[]`; os demais campos continuam presentes.

### 6.3 Falhas

- Personagem inexistente: `404 Not Found`, com o corpo de erro definido na SPEC-01; nenhum arquivo é baixado.
- Identificador malformado: `400 Bad Request`, seguindo o mesmo contrato de erro.

## 7. Requisitos técnicos

- Usar um DTO de exportação composto por DTOs `record`; não serializar entidades JPA diretamente.
- O Controller delega a montagem da ficha ao Service e define os cabeçalhos HTTP. A leitura do personagem e do inventário deve ocorrer em uma operação de serviço somente de leitura.
- Reutilizar a serialização JSON já disponível no projeto. Não adicionar dependências sem aprovação.
- Os dados da exportação vêm somente do PostgreSQL. A operação não altera o banco e não depende da disponibilidade da API pública no momento do download.
- Manter os nomes de código, campos JSON e mensagens de erro em inglês, conforme `CONVENTIONS.md`.

## 8. Regras de negócio

- O arquivo representa o estado salvo no momento da requisição; não é um snapshot histórico.
- O inventário contém apenas os itens associados ao personagem solicitado, com seus estados atuais.
- Equipamentos compartilhados aparecem apenas se fizerem parte do inventário desse personagem.
- A categoria ausente de um equipamento permanece `null`.

## 9. Critérios de aceite

- [x] O endpoint retorna `200`, JSON válido e cabeçalhos de download com o nome `character-{id}.json`.
- [x] O JSON contém todos os campos do personagem e todos os itens de seu inventário com `id`, `externalId`, `name` e `category` do equipamento e `equipped`.
- [x] Um personagem sem itens retorna `inventory: []`.
- [x] A exportação reflete os dados persistidos e não chama a API externa nem grava no banco.
- [x] Personagem inexistente retorna `404`; identificador malformado retorna `400`, ambos sem arquivo.
- [x] Testes automatizados cobrem conteúdo, inventário vazio, cabeçalhos e erros; o build passa com Java 21.
- [x] O responsável pelo projeto aprova a implementação antes de marcar a SPEC como CONCLUÍDA.

## 10. Estratégia de testes

- Testar o endpoint com um personagem e itens de inventário controlados, conferindo campos JSON e cabeçalhos.
- Testar inventário vazio, categoria ausente, personagem inexistente e identificador malformado.
- Verificar que a exportação não consulta a API pública e não modifica dados.
- Executar os testes e o build pelo Gradle Wrapper com Java 21 após a implementação.

## 11. Decisões registradas e pendências

1. O formato é JSON; o endpoint, o nome do arquivo e os cabeçalhos seguem a seção 6.1.
2. Todos os campos da ficha e os dados de inventário descritos na seção 6.2 serão exportados.
3. Os dados vêm do estado atual do PostgreSQL, sem nova consulta externa.
4. `404` para personagem ausente e `inventory: []` para inventário vazio foram aprovados.
5. O botão no Angular será tratado na revisão da SPEC-05, não nesta etapa.
6. As SPECs dependentes foram concluídas antes da implementação.

## 12. Histórico de alterações

| Data | Alteração |
| --- | --- |
| 2026-11-29 | Estrutura inicial criada. |
| 2026-11-30 | Contrato de exportação redigido para revisão com base nas decisões aceitas pelo aluno. |
| 2026-11-30 | Especificação aprovada pelo responsável pelo projeto; implementação condicionada à conclusão das dependências. |
| 2026-12-01 | Contrato de equipamento alinhado à SPEC-03 por decisão do responsável pelo projeto; dependências concluídas. |
| 2026-12-01 | Endpoint de exportação implementado e testado com MockMvc e PostgreSQL real; build com Java 21 aprovado. Aguardando revisão do responsável antes de concluir a SPEC. |
| 2026-12-01 | Implementação aprovada pelo responsável; SPEC concluída. A extensão da SPEC-06 acrescenta `equippedQuantity` ao inventário exportado. |
| 2026-12-02 | `quantity` removido dos itens exportados, conforme a revisão da SPEC-03; `equippedQuantity` já havia sido removido pela revisão da SPEC-06. |
