# SPEC-03 — Gerenciamento de inventário

## 1. Identificação e status

- **Etapa:** SPEC-03.
- **Status:** APROVADA.

## 2. Objetivo

Associar equipamentos a personagens, gerenciar quantidades e estado de equipado e preservar o catálogo compartilhado entre personagens.

## 3. Contexto e dependências

- A implementação depende do CRUD de personagens da SPEC-01 e da consulta de equipamentos da SPEC-02. A documentação é antecipada nesta branch por decisão do responsável pelo projeto.
- O escopo acadêmico registrado em `docs/HANDOFF.md` define `Equipment` e `InventoryItem`, quantidade positiva, incremento ao adicionar item existente e exclusão do inventário quando o personagem é excluído.
- A SPEC-04 utilizará os dados do inventário na exportação da ficha.

## 4. Escopo

- Persistir um registro local de equipamento com `id`, `externalId`, `name`, `category`, `weight` opcional e `description` opcional.
- Persistir `InventoryItem` com `id`, personagem, equipamento, `quantity` e `equipped`.
- Listar, adicionar, alterar quantidade, equipar ou desequipar e remover itens do inventário de um personagem.
- Excluir itens do inventário quando o personagem for excluído, preservando equipamentos compartilhados.

## 5. Fora do escopo

- Compra, venda, valor monetário, capacidade de carga e limite de itens equipados.
- Itens personalizados fora do catálogo 2014, transferência entre personagens e histórico de alterações.
- Exportação JSON e interface web.
- Atualização automática de equipamentos locais quando a API externa mudar.

## 6. Requisitos funcionais

### 6.1 Modelo

Um personagem tem zero ou mais `InventoryItem`. Cada item liga exatamente um personagem a exatamente um `Equipment`. Um mesmo equipamento pode ser usado por vários personagens. O par personagem/equipamento é único no inventário, para que adições repetidas incrementem a quantidade.

### 6.2 Operações propostas

| Operação | Método e rota | Entrada | Resultado de sucesso |
| --- | --- | --- | --- |
| Listar inventário | `GET /api/characters/{characterId}/inventory-items` | Nenhuma | `200 OK`, lista; `[]` se vazia |
| Adicionar equipamento | `POST /api/characters/{characterId}/inventory-items` | `externalId`, `quantity` | `201 Created` para item novo; `200 OK` quando incrementa item existente |
| Definir quantidade | `PUT /api/characters/{characterId}/inventory-items/{itemId}/quantity` | `quantity` | `200 OK`, item atualizado |
| Definir estado equipado | `PUT /api/characters/{characterId}/inventory-items/{itemId}/equipped` | `equipped` | `200 OK`, item atualizado |
| Remover item | `DELETE /api/characters/{characterId}/inventory-items/{itemId}` | Nenhuma | `204 No Content` |

Cada resposta de item inclui `id`, `equipment` (`id`, `externalId`, `name`, `category`, `weight`, `description`), `quantity` e `equipped`. A listagem usa a mesma representação. A criação de item novo retorna `Location` para o recurso, caso uma rota de consulta individual seja aprovada.

### 6.3 Falhas

- Personagem ou item inexistente: `404 Not Found`. Um item de outro personagem também retorna `404`.
- `externalId` vazio, `quantity` ausente ou não positiva, ou `equipped` ausente: `400 Bad Request`.
- Equipamento inexistente na API externa: `404 Not Found`; indisponibilidade da origem: `502 Bad Gateway`.
- Os corpos de erro seguem o contrato da SPEC-01.

## 7. Requisitos técnicos

- Usar entidades JPA `Equipment` e `InventoryItem`, Repositories para persistência e Services para as regras; Controllers usam DTOs `record`.
- Garantir unicidade de `Equipment.externalId` e do par personagem/equipamento no banco, além da verificação no serviço.
- Executar adição, atualização e exclusão em transações. Evitar perda de incrementos em adições simultâneas; a estratégia de concorrência está em decisões pendentes.
- Consultar a API externa ao adicionar um equipamento ainda não registrado localmente. Equipamentos já registrados podem reutilizar os dados locais.
- A exclusão de personagem da SPEC-01 deve remover seus `InventoryItem` sem excluir `Equipment`; o serviço e os testes de personagem serão atualizados nesta etapa.
- Não adicionar dependências sem aprovação.

## 8. Regras de negócio

- `quantity` deve ser inteiro positivo. Para remover totalmente um item, use `DELETE`, não quantidade zero.
- Adicionar novamente o mesmo `externalId` ao mesmo personagem soma a quantidade informada à existente, preservando `equipped`.
- Um novo item começa com `equipped = false`.
- Definir a quantidade substitui o valor existente; não soma.
- Definir `equipped` altera apenas esse estado. Não há limite de itens equipados nesta etapa.
- Remover um item não remove o equipamento local nem itens de outros personagens.
- Excluir um personagem remove apenas seus itens de inventário; equipamentos permanecem no catálogo local.

## 9. Critérios de aceite

- [ ] É possível listar o inventário de um personagem, inclusive vazio.
- [ ] Adicionar equipamento válido cria um item com quantidade positiva e `equipped = false`.
- [ ] Adicionar novamente o mesmo equipamento incrementa a quantidade sem duplicar o item.
- [ ] É possível substituir quantidade, equipar, desequipar e remover um item.
- [ ] Quantidade zero ou negativa e campos obrigatórios ausentes retornam `400`.
- [ ] Personagem/item inexistente ou item de outro personagem retorna `404`.
- [ ] O mesmo equipamento pode constar em inventários diferentes sem duplicar seu registro local.
- [ ] Excluir personagem remove seus itens, preservando o equipamento e inventários de outros personagens.
- [ ] Testes cobrem as regras e o build passa com Java 21.
- [ ] O responsável pelo projeto aprova a implementação antes de marcar a SPEC como CONCLUÍDA.

## 10. Estratégia de testes

- Testar criação, incremento, alteração de quantidade, equipamento inicial desequipado, alternância de estado e remoção.
- Testar validação, ausência de personagem/item, acesso a item de outro personagem e falhas da API externa.
- Testar compartilhamento de equipamento e exclusão de personagem sem apagar dados de outros personagens.
- Testar adições simultâneas conforme a estratégia de concorrência aprovada.
- Executar testes automatizados sem depender da disponibilidade da API externa.

## 11. Decisões pendentes

1. Confirmar rotas, status e DTOs da seção 6, inclusive se haverá consulta individual de item para sustentar o cabeçalho `Location`.
2. Confirmar que `externalId` é o `index` da API 2014 e definir como representar categoria, descrição e peso ausentes ou variáveis conforme a SPEC-02.
3. Escolher a estratégia para adições simultâneas e conflito de unicidade.
4. Confirmar que equipamentos locais permanecem após exclusão do último item que os referencia.
5. Aprovar esta especificação antes de implementar inventário.

## 12. Histórico de alterações

| Data | Alteração |
| --- | --- |
| 2026-11-29 | Estrutura inicial criada. |
| 2026-11-29 | Modelo, operações e regras de inventário propostos para revisão. |
| 2026-11-29 | Especificação aprovada pelo responsável pelo projeto; decisões da seção 11 serão fechadas antes da implementação. |
