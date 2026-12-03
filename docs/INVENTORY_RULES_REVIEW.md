# Revisão do inventário e das regras de D&D 5e (2014)

> Registro histórico da decisão anterior. A revisão de 2026-12-01 substituiu `equippedQuantity` pelo booleano `equipped`; consulte a SPEC-06 para o contrato atual. Em 2026-12-02, a quantidade também foi removida do inventário (SPEC-03).

**Data:** 2026-12-01. **Objetivo:** registrar pontos para a revisão de 2026-12-02. Este documento não altera as SPECs aprovadas nem implementa novas regras.

## O que o sistema faz hoje

`InventoryService` aceita qualquer item do catálogo `/api/2014/equipment`, desde que o identificador exista. Cada par personagem/equipamento tem `quantity > 0` e um único booleano `equipped`. O serviço permite mudar esse booleano sem verificar o tipo do objeto ou os demais itens equipados. O equipamento local guarda apenas `externalId`, `name` e `category`.

## Pontos para decidir

| Prioridade | Situação permitida hoje | Por que revisar |
| --- | --- | --- |
| Adiada | Marcar corda, ração ou outro objeto de uso geral como `equipped`. | O responsável optou por não restringir objetos de uso geral nesta revisão. |
| Alta | Marcar simultaneamente duas armaduras, dois itens de cabeça ou várias armas como `equipped`. | As [regras de itens mágicos de 2014](https://www.dndbeyond.com/sources/dnd/basic-rules-2014/magic-items) dizem que normalmente não se veste mais de uma armadura ou um item de cabeça; admitem exceções decididas pelo mestre. As [regras de equipamento](https://www.dndbeyond.com/sources/dnd/basic-rules-2014/equipment) concedem o benefício de apenas um escudo por vez. Uma arma de duas mãos exige ambas as mãos **ao atacar**, o que não significa necessariamente proibir que arma e escudo constem do inventário. |
| Alta | Ter `quantity = 3` para uma espada e apenas `equipped = true/false` para o grupo inteiro. | O modelo não informa quantas unidades estão em uso. É preciso decidir se o booleano significa “ao menos uma unidade em uso” ou se equipamentos utilizáveis devem ser representados individualmente. |
| Média | Cadastrar qualquer texto não vazio como raça e classe, mesmo existindo rotas de consulta ao catálogo. | A SPEC-01 aceitou texto livre. A consulta ao catálogo da SPEC-02 não valida o cadastro do personagem. Isso permite fichas com nomes inexistentes, caso o objetivo seja representar apenas opções do catálogo. |
| Fora do escopo | Carregar quantidade ilimitada de itens, independentemente da Força. | O responsável decidiu ignorar peso e capacidade de carga. |

**Não tratar como equipar inválido automaticamente:** um personagem pode vestir armadura sem proficiência, mas sofre consequências nas [regras de armadura](https://www.dndbeyond.com/sources/dnd/basic-rules-2014/equipment). Armaduras pesadas também podem reduzir a velocidade quando a Força é insuficiente. Essas regras só precisam de cálculo se a aplicação passar a calcular efeitos de jogo.

**Fora do catálogo atual:** a API documenta [equipamentos](https://docs.dnd5eapi.co/api/get-an-equipment-item-by-index) e [itens mágicos](https://docs.dnd5eapi.co/api/get-a-magic-item-by-index) separadamente. Nossa integração usa apenas equipamentos. O limite de três itens mágicos em sintonia e as regras de itens de cabeça da [edição de 2014](https://www.dndbeyond.com/sources/dnd/basic-rules-2014/magic-items) são referências para uma possível ampliação, não regras que o back atual deveria aplicar a itens que nem cadastra. A busca atual por `helmet` em `/api/dnd/equipment` não retornou resultados; o exemplo dos dois capacetes é hipotético no catálogo disponível hoje.

## Decisões para a próxima revisão

- Ignorar peso, capacidade de carga e tempo para vestir ou retirar itens. Não restringir corda e outros objetos de uso geral por enquanto.
- Tratar conflito entre escudos e entre armas empunhadas com erro `409`, sem troca automática.
- Tratar a ambiguidade entre `quantity` e `equipped` com `equippedQuantity`. O responsável confirmou que duas armas iguais podem estar em uso, mas três não.
- Tratar armas com a propriedade `two-handed` quando essa informação estiver presente; não inventar uma regra para armas sem essa propriedade.
- Aceitar como limitação a ausência de espaços específicos para capacete, botas e peito no catálogo de equipamentos utilizado.

**Dados disponíveis na API:** respostas reais de `/api/2014/equipment/shield` e `/api/2014/equipment/chain-mail` trazem `equipment_category = armor` e `armor_category = Shield` ou `Heavy`. A resposta de `/api/2014/equipment/greatsword` traz `equipment_category = weapon` e `properties` contendo `two-handed`; `longsword` traz `versatile`. A [documentação da API de equipamentos](https://docs.dnd5eapi.co/api/get-an-equipment-item-by-index) descreve a consulta. Não há um campo geral de espaço corporal para `helmet`, `boots` ou `chest` nesse recurso. O `DndApiClient.EquipmentResource` e a entidade local `Equipment` ainda não guardam `armor_category` ou `properties`; implementar essas validações exigirá transportar e persistir os dados relevantes. Equipamentos já salvos precisarão de uma decisão de atualização desses metadados.

**Interpretação importante:** três espadas no inventário são válidas. O conflito existe se três unidades estiverem marcadas como empunhadas. Uma arma de duas mãos precisa das duas mãos **ao atacar**; isso não impede guardá-la junto com um escudo. Ver [regras de armas e escudos de 2014](https://www.dndbeyond.com/sources/dnd/basic-rules-2014/equipment).

**Modelo proposto para discussão:** substituir o booleano `equipped` por `equippedQuantity`, com `0 <= equippedQuantity <= quantity`. Para armas de uma mão, cada unidade em uso ocupa uma mão; uma arma com `two-handed` ocupa duas; escudo ocupa uma e fica limitado a uma unidade em uso. A soma das mãos ocupadas não pode superar duas. Assim, três espadas iguais no inventário com duas em uso são válidas; três em uso retornam conflito. A exportação JSON e a rota de atualização precisarão refletir a mudança. O limite de mãos não calcula ataques: nas [regras de combate de 2014](https://www.dndbeyond.com/sources/dnd/basic-rules-2014/combat), o ataque adicional com duas armas normalmente exige armas leves. Como o back não guarda talentos ou regras de ataque, ele não deve prometer que duas espadas longas concedem esse ataque adicional.

## Perguntas para a próxima revisão

1. Vale validar raça e classe contra o catálogo em uma etapa futura, ou manter a escolha livre prevista na SPEC-01?

**Implementação:** o contrato, a persistência, a atualização sob demanda dos metadados antigos e os testes estão registrados na `SPEC-06-equipment-use.md`. O limite de armaduras desta revisão é uma armadura não escudo por personagem. A revisão do responsável ainda está pendente.
