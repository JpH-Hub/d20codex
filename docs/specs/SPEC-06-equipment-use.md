# SPEC-06 — Regras de uso de equipamentos

## Status

CONCLUÍDA. Implementação aprovada pelo responsável em 2026-12-01.

## Dependência e objetivo

A SPEC-03 está concluída. Esta extensão limita equipamentos em uso sem alterar a posse de itens: cada item de inventário pode estar em uso ou não; escudos e armaduras respeitam seus limites, com troca automática de armadura. A exportação da SPEC-04 reflete o estado atualizado.

## Contrato

- Cada item de inventário é uma única entrada por personagem e equipamento, sem quantidade. `equipped` indica se essa entrada está em uso.
- `PUT /api/characters/{characterId}/inventory-items/{itemId}/equipped` aceita `{"equipped":true}` ou `{"equipped":false}`. A rota e o campo `equippedQuantity` foram removidos da API, assim como a rota e o campo `quantity`.
- A exportação inclui `equipped`, sem `quantity` nem `equippedQuantity`.
- Ao equipar uma arma sem mãos livres, as armas em uso são desequipadas automaticamente. Uma arma de duas mãos também desequipa o escudo. A troca ocorre na mesma transação.
- Ao equipar uma armadura não escudo, a armadura em uso é desequipada automaticamente na mesma transação. Escudo não entra nessa troca.
- Equipar um segundo escudo retorna `409` com `Only one shield can be equipped`, sem troca automática. Equipar um escudo sem mão livre retorna `409` com `Not enough free hands to equip {nome}`.

## Regras

- Cada arma comum em uso ocupa uma mão; arma marcada `two-handed` ocupa duas. Escudo em uso ocupa uma mão. A soma por personagem não pode passar de duas. Duas armas de equipamentos diferentes podem ocupar as duas mãos.
- No máximo um escudo e uma armadura não escudo podem estar em uso por personagem. A API informa `armor_category` para separar escudo das armaduras e `properties` para identificar `two-handed`.
- Equipamentos de outras categorias mantêm o comportamento existente, sem limite de espaço ou bloqueio de `equipped`. Não validar peso, tempo, proficiência, talentos, ataques, raça ou classe nesta etapa.
- Metadados ausentes em equipamentos já persistidos são buscados na API ao tentar equipá-los; os novos equipamentos salvam os metadados no cadastro. A exportação continua usando apenas o banco.
- Alterações de uso do inventário são serializadas pelo bloqueio do personagem já utilizado na adição de itens.

## Verificação

Testar pilha de armas com uso booleano, troca por terceira arma, troca por arma de duas mãos com escudo, dois escudos, troca de armadura preservando escudo e armas, exportação e registros antigos sem metadados. Executar o build e, quando Docker estiver disponível, testar os endpoints e a persistência com PostgreSQL real.

## Histórico

| Data | Alteração |
| --- | --- |
| 2026-12-01 | Regras definidas a partir das decisões do responsável; implementação autorizada. |
| 2026-12-01 | Implementação e testes Java concluídos; roteiro HTTP/PostgreSQL validou conflitos, persistência, exportação, registros legados e duas requisições concorrentes. Aguardando revisão para marcar a SPEC como concluída. |
| 2026-12-01 | Implementação aprovada pelo responsável; SPEC concluída. |
| 2026-12-01 | Revisão autorizada pelo responsável: removida a quantidade em uso; cada item usa apenas `equipped`. A coluna antiga `equipped_quantity`, quando existente no banco, fica sem uso até uma futura migração. |
| 2026-12-01 | Troca automática de armas autorizada: libera armas em uso quando faltam mãos; arma de duas mãos também libera o escudo. |
| 2026-12-02 | Quantidade removida do inventário (revisão da SPEC-03). `docs/migrations/2026-12-02-remove-inventory-quantity.sql` remove as colunas `quantity` e `equipped_quantity`. |
| 2026-12-02 | Correção autorizada pelo responsável: equipar armadura com outra em uso não desequipava a anterior e retornava `409` com mensagem genérica sobre mãos. Agora a armadura anterior é desequipada automaticamente; os conflitos de escudo e de mãos têm mensagens próprias. |
