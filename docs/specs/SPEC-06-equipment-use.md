# SPEC-06 — Regras de uso de equipamentos

## Status

CONCLUÍDA. Implementação aprovada pelo responsável em 2026-12-01.

## Dependência e objetivo

A SPEC-03 está concluída. Esta extensão limita equipamentos em uso sem alterar a posse de itens: duas armas iguais podem ser empunhadas, três não; escudos e armaduras respeitam seus limites. A exportação da SPEC-04 deve refletir o estado atualizado.

## Contrato

- `quantity` continua representando unidades possuídas. `equippedQuantity` representa unidades em uso, de zero a `quantity`; `equipped` continua na resposta como `equippedQuantity > 0` para compatibilidade.
- `PUT /api/characters/{characterId}/inventory-items/{itemId}/equipped` continua aceitando `equipped: true/false`. `false` define zero; `true` garante ao menos uma unidade em uso sem reduzir duas unidades já equipadas.
- `PUT /api/characters/{characterId}/inventory-items/{itemId}/equipped-quantity` aceita `equippedQuantity` inteiro entre zero e `quantity`.
- A exportação inclui `equippedQuantity` em cada item, mantendo `equipped`.
- Quantidade em uso inválida ou redução da quantidade possuída abaixo da quantidade em uso retorna `400`. Conflito com outro equipamento em uso retorna `409`, sem desequipar itens automaticamente.

## Regras

- Cada arma comum em uso ocupa uma mão; arma marcada `two-handed` ocupa duas. Escudo em uso ocupa uma mão. A soma por personagem não pode passar de duas.
- No máximo um escudo e uma armadura não escudo podem estar em uso por personagem. A API informa `armor_category` para separar escudo das armaduras e `properties` para identificar `two-handed`.
- Equipamentos de outras categorias mantêm o comportamento existente, sem limite de espaço ou bloqueio de `equipped`. Não validar peso, tempo, proficiência, talentos, ataques, raça ou classe nesta etapa.
- Metadados ausentes em equipamentos já persistidos são buscados na API ao tentar equipá-los; os novos equipamentos salvam os metadados no cadastro. A exportação continua usando apenas o banco.
- Alterações de uso do inventário são serializadas pelo bloqueio do personagem já utilizado na adição de itens.

## Verificação

Testar duas armas iguais, terceira arma, escudo com arma de duas mãos, dois escudos, duas armaduras, quantidade possuída menor que a em uso, compatibilidade da rota booleana, exportação e registros antigos sem metadados. Executar o build e, quando Docker estiver disponível, testar os endpoints e a persistência com PostgreSQL real.

## Histórico

| Data | Alteração |
| --- | --- |
| 2026-12-01 | Regras definidas a partir das decisões do responsável; implementação autorizada. |
| 2026-12-01 | Implementação e testes Java concluídos; roteiro HTTP/PostgreSQL validou conflitos, persistência, exportação, registros legados e duas requisições concorrentes. Aguardando revisão para marcar a SPEC como concluída. |
| 2026-12-01 | Implementação aprovada pelo responsável; SPEC concluída. |
