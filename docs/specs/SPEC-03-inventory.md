# SPEC-03 — Gerenciamento de inventário

## 1. Identificação e status

- **Etapa:** SPEC-03.
- **Status:** CONCLUÍDA.

## 2. Objetivo

Associar equipamentos a personagens, gerenciar o estado de equipado e preservar o catálogo compartilhado entre personagens. Cada personagem tem no máximo uma entrada por equipamento; o inventário não controla quantidade.

## 3. Contexto e dependências

- A implementação depende do CRUD de personagens da SPEC-01 e da consulta de equipamentos da SPEC-02. A documentação é antecipada nesta branch por decisão do responsável pelo projeto.
- O escopo acadêmico registrado em `docs/HANDOFF.md` definia `Equipment` e `InventoryItem`, quantidade positiva, incremento ao adicionar item existente e exclusão do inventário quando o personagem é excluído. A revisão de 2026-12-02 removeu a quantidade: cada entrada fica guardada ou equipada.
- A SPEC-04 utilizará os dados do inventário na exportação da ficha.

## 4. Escopo

- Persistir um registro local de equipamento com `id`, `externalId`, `name` e `category`. `weight` e `description` continuam disponíveis apenas na consulta da SPEC-02.
- Persistir `InventoryItem` com `id`, personagem, equipamento e `equipped`.
- Listar, adicionar, equipar ou desequipar e remover itens do inventário de um personagem.
- Excluir itens do inventário quando o personagem for excluído, preservando equipamentos compartilhados.

## 5. Fora do escopo

- Compra, venda, valor monetário, capacidade de carga e limite de itens equipados.
- Itens personalizados fora do catálogo 2014, transferência entre personagens e histórico de alterações.
- Exportação JSON e interface web.
- Atualização automática de equipamentos locais quando a API externa mudar.

## 6. Requisitos funcionais

### 6.1 Modelo

Um personagem tem zero ou mais `InventoryItem`. Cada item liga exatamente um personagem a exatamente um `Equipment`. Um mesmo equipamento pode ser usado por vários personagens. O par personagem/equipamento é único no inventário: cada entrada representa um único equipamento, guardado ou equipado.

### 6.2 Operações propostas

| Operação | Método e rota | Entrada | Resultado de sucesso |
| --- | --- | --- | --- |
| Listar inventário | `GET /api/characters/{characterId}/inventory-items` | Nenhuma | `200 OK`, lista; `[]` se vazia |
| Adicionar equipamento | `POST /api/characters/{characterId}/inventory-items` | `externalId` | `201 Created`, item criado; `409 Conflict` se o equipamento já está no inventário |
| Definir estado equipado | `PUT /api/characters/{characterId}/inventory-items/{itemId}/equipped` | `equipped` | `200 OK`, item atualizado |
| Remover item | `DELETE /api/characters/{characterId}/inventory-items/{itemId}` | Nenhuma | `204 No Content` |

Cada resposta de item inclui `id`, `equipment` (`id`, `externalId`, `name`, `category`) e `equipped`. A listagem usa a mesma representação. A criação de item novo retorna o item no corpo, sem `Location` nesta etapa.

### 6.3 Falhas

- Personagem ou item inexistente: `404 Not Found`. Um item de outro personagem também retorna `404`.
- `externalId` vazio ou malformado, ou `equipped` ausente: `400 Bad Request`. Um campo `quantity` enviado por clientes antigos é ignorado.
- Equipamento já presente no inventário do personagem: `409 Conflict` com `{"message":"Equipment already in inventory: {externalId}"}`. Nada é alterado.
- Equipamento inexistente na API externa: `404 Not Found`; indisponibilidade da origem: `502 Bad Gateway`.
- Os corpos de erro seguem o contrato da SPEC-01.

## 7. Requisitos técnicos

- Usar entidades JPA `Equipment` e `InventoryItem`, Repositories para persistência e Services para as regras; Controllers usam DTOs `record`.
- Garantir unicidade de `Equipment.externalId` e do par personagem/equipamento no banco, além da verificação no serviço.
- Executar adição, atualização e exclusão em transações. Evitar entradas duplicadas em adições simultâneas; a estratégia de concorrência está nas decisões registradas.
- Consultar a API externa ao adicionar um equipamento ainda não registrado localmente. Equipamentos já registrados podem reutilizar os dados locais.
- A exclusão de personagem da SPEC-01 deve remover seus `InventoryItem` sem excluir `Equipment`; o serviço e os testes de personagem serão atualizados nesta etapa.
- Não adicionar dependências sem aprovação.

## 8. Regras de negócio

- O inventário não tem quantidade. Cada personagem possui no máximo uma entrada por equipamento.
- Adicionar novamente o mesmo `externalId` ao mesmo personagem retorna `409` e preserva a entrada existente, inclusive `equipped`.
- Um novo item começa com `equipped = false`.
- Definir `equipped` altera apenas esse estado. Não há limite de itens equipados nesta etapa.
- Remover um item não remove o equipamento local nem itens de outros personagens.
- Excluir um personagem remove apenas seus itens de inventário; equipamentos permanecem no catálogo local.

## 9. Critérios de aceite

- [x] É possível listar o inventário de um personagem, inclusive vazio.
- [x] Adicionar equipamento válido cria um item com `equipped = false`.
- [x] Adicionar novamente o mesmo equipamento retorna `409` sem duplicar nem alterar o item.
- [x] É possível equipar, desequipar e remover um item.
- [x] `externalId` inválido e campos obrigatórios ausentes retornam `400`.
- [x] Personagem/item inexistente ou item de outro personagem retorna `404`.
- [x] O mesmo equipamento pode constar em inventários diferentes sem duplicar seu registro local.
- [x] Excluir personagem remove seus itens, preservando o equipamento e inventários de outros personagens.
- [x] Testes cobrem as regras e o build passa com Java 21.
- [x] O responsável pelo projeto aprova a implementação antes de marcar a SPEC como CONCLUÍDA.

## 10. Estratégia de testes

- Testar criação, rejeição de equipamento repetido, equipamento inicial desequipado, alternância de estado e remoção.
- Testar validação, ausência de personagem/item, acesso a item de outro personagem e falhas da API externa.
- Testar compartilhamento de equipamento e exclusão de personagem sem apagar dados de outros personagens.
- Testar adições simultâneas conforme a estratégia de concorrência aprovada.
- Executar testes automatizados sem depender da disponibilidade da API externa.

## 11. Decisões registradas

1. Usar as quatro rotas da seção 6.2; a rota de quantidade foi removida em 2026-12-02. Não adicionar consulta individual nem cabeçalho `Location` nesta etapa.
2. `externalId` é o `index` da API 2014. Persistir apenas `name` e `category` junto dele; não persistir `weight` ou `description`. Quando a origem não informar categoria, guardar `null`.
3. Serializar adições ao mesmo personagem por bloqueio pessimista. Restrições de unicidade no banco evitam duplicação; a segunda adição do mesmo equipamento ao mesmo personagem retorna `409`; conflitos entre personagens na criação simultânea do mesmo equipamento retornam `409`.
4. Equipamentos locais permanecem após exclusão do último item que os referencia.
5. O plano e a implementação foram aprovados pelo responsável pelo projeto.

## 12. Histórico de alterações

| Data | Alteração |
| --- | --- |
| 2026-11-29 | Estrutura inicial criada. |
| 2026-11-29 | Modelo, operações e regras de inventário propostos para revisão. |
| 2026-11-29 | Especificação aprovada pelo responsável pelo projeto; decisões da seção 11 serão fechadas antes da implementação. |
| 2026-12-01 | Plano aprovado, com remoção de `weight` e `description` do equipamento persistido por decisão do responsável pelo projeto; implementação iniciada. |
| 2026-12-01 | Implementação aprovada pelo responsável pelo projeto; SPEC-03 marcada como CONCLUÍDA. Build e testes automatizados passaram. |
| 2026-12-01 | Teste de ponta a ponta com Docker e PostgreSQL 17.12 confirmou os relacionamentos JPA, o inventário compartilhado, a exclusão e a limpeza dos dados de teste. A concorrência simultânea ainda não foi testada com PostgreSQL real. |
| 2026-12-02 | Revisão autorizada pelo responsável: quantidade removida do inventário. `quantity` saiu da entidade, dos DTOs e da exportação; a rota `PUT .../quantity` foi removida; adicionar equipamento repetido retorna `409`. Bancos existentes devem executar `docs/migrations/2026-12-02-remove-inventory-quantity.sql`. Aguardando revisão do responsável. |
