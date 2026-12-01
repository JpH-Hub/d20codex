# SPEC-07 — Interface de inventário, equipamento e exportação

## Status e dependências

APROVADA. Implementação após a conclusão da SPEC-05. A API Spring das SPECs 03, 04 e 06 já está concluída. O código desta etapa ficará no repositório `d20codex-web`.

## Objetivo

Permitir testar pela interface o fluxo completo: criar um personagem, procurar equipamentos, adicioná-los ao inventário, alterar unidades em uso, observar conflitos e baixar a ficha JSON.

## Funcionalidades

1. Selecionar um personagem da lista e visualizar seus dados e inventário.
2. Buscar equipamentos por nome no catálogo e adicioná-los pela propriedade `externalId`, informando uma quantidade positiva. A resposta `201` indica novo item; `200` indica soma à pilha existente.
3. Mostrar `quantity` e `equippedQuantity` de cada item. Permitir definir unidades em uso de zero a `quantity`, usando o ID numérico `itemId` devolvido pela API nas requisições seguintes.
4. Exibir mensagens claras para `400`, `404`, `409` e `502`, inclusive conflito de mãos, escudo ou armadura. Não desequipar itens automaticamente; o usuário pode reduzir `equippedQuantity` e tentar novamente.
5. Baixar `GET /api/characters/{id}/export` como arquivo JSON, preservando o nome indicado pelo Spring ou usando `character-{id}.json`.
6. Mostrar estados de carregamento, lista vazia e erro. Atualizar a tela após cada mutação sem recarga manual.

## Contrato e arquitetura

- O Angular usa somente o BFF da SPEC-05. O BFF encaminha `GET /api/characters/{id}`, `GET/POST /api/characters/{id}/inventory-items`, `PUT /api/characters/{id}/inventory-items/{itemId}/equipped-quantity`, `GET /api/dnd/equipment` e `GET /api/characters/{id}/export` ao Spring.
- `externalId`, como `longsword`, identifica o catálogo; `itemId` é o ID numérico da linha de inventário devolvido pelo Spring. Não confundi-los na interface.
- A regra de mãos, escudo, armadura e quantidade permanece exclusivamente no Spring. O BFF preserva status e corpo de erro, além dos cabeçalhos necessários ao download.
- Reutilizar componentes e services da SPEC-05. Não criar uma segunda camada de estado, biblioteca de UI ou dependência para regras de D&D.

## Fora do escopo

- Login, permissões, edição/exclusão de personagem, exclusão de item, regras extras de D&D, troca automática de equipamento e PDF.
- Persistência no navegador ou acesso direto do Angular à API pública, ao Spring ou ao banco.

## Critérios de aceite e verificação

- [ ] O fluxo de criação até download funciona com Angular → BFF → Spring → PostgreSQL e, na primeira inclusão de equipamento, API pública de D&D.
- [ ] Duas `longsword` em uso são aceitas; três, uma arma de duas mãos com escudo ou mãos ocupadas são rejeitadas com mensagem visível.
- [ ] A tela distingue quantidade possuída de quantidade em uso e permite liberar mãos antes de equipar outro item.
- [ ] O arquivo exportado contém o personagem e o estado atualizado do inventário.
- [ ] Testes focados cobrem a comunicação HTTP, um sucesso e um conflito de equipamento; builds do Angular e BFF passam.
- [ ] O responsável aprova a implementação antes de marcar esta SPEC como CONCLUÍDA.

## Histórico

| Data | Alteração |
| --- | --- |
| 2026-12-01 | Proposta criada para o fluxo completo solicitado pelo responsável, preservando a base mínima da SPEC-05. |
| 2026-12-01 | Plano aprovado pelo responsável; implementação condicionada à conclusão da SPEC-05. |
