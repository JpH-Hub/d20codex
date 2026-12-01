# Requisições da API para a apresentação

Os comandos abaixo já contêm URL completa, método, cabeçalhos e corpo. Copie um comando `curl` para a importação do Postman. No Bruno, copie o método, a URL e o corpo JSON do comando. Em outra máquina, a API inicia por padrão em `http://localhost:8080`. Se você a iniciar na porta 8081, troque `8080` por `8081` nos comandos.

**Os IDs são exemplos.** Nos comandos abaixo, o personagem `1` possui os itens de inventário `1` (longsword), `2` (shield) e `3` (greatsword). Após cada `POST`, copie o `id` que aparece no nível principal da resposta e substitua o número correspondente nas URLs seguintes. O `equipment.id` dentro do objeto `equipment` identifica o equipamento compartilhado; ele **não** é o `{itemId}` das rotas de inventário. O PostgreSQL pode gerar IDs maiores mesmo depois de excluir registros.

## Fluxo rápido para a apresentação

Execute na ordem. A consulta ao catálogo é opcional se o tempo estiver curto. Antes, inicie o PostgreSQL e a aplicação Spring conforme o [README](../README.md#iniciar-em-outra-máquina).

### 1. Consultar o índice de um equipamento (opcional)

O `index` retornado pelo catálogo é o `externalId` usado para adicionar o item.

```bash
curl --request GET --url 'http://localhost:8080/api/dnd/equipment?name=longsword'
```

### 2. Criar um personagem

Esperado: `201`. Copie o `id` no nível principal da resposta. Se ele não for `1`, substitua `1` nas próximas URLs do personagem.

```bash
curl --request POST --url 'http://localhost:8080/api/characters' --header 'Content-Type: application/json' --data-raw '{"name":"Herói da Apresentação","race":"Elf","characterClass":"Fighter","level":1,"strength":16,"dexterity":12,"constitution":14,"intelligence":10,"wisdom":11,"charisma":10}'
```

### 3. Adicionar uma longsword

Esperado: `201` quando o item ainda não pertence ao personagem. Copie o `id` principal da resposta: ele é o ID do item de inventário da longsword. Substitua o item `1` abaixo se necessário.

```bash
curl --request POST --url 'http://localhost:8080/api/characters/1/inventory-items' --header 'Content-Type: application/json' --data-raw '{"externalId":"longsword","quantity":1}'
```

### 4. Equipar a longsword

Esperado: `200` e `equipped: true`.

```bash
curl --request PUT --url 'http://localhost:8080/api/characters/1/inventory-items/1/equipped' --header 'Content-Type: application/json' --data-raw '{"equipped":true}'
```

### 5. Adicionar um shield

Copie o `id` principal da resposta como ID do item de inventário do shield. Substitua o item `2` abaixo se necessário.

```bash
curl --request POST --url 'http://localhost:8080/api/characters/1/inventory-items' --header 'Content-Type: application/json' --data-raw '{"externalId":"shield","quantity":1}'
```

### 6. Equipar o shield

Esperado: `200`. A longsword e o shield agora ocupam as duas mãos.

```bash
curl --request PUT --url 'http://localhost:8080/api/characters/1/inventory-items/2/equipped' --header 'Content-Type: application/json' --data-raw '{"equipped":true}'
```

### 7. Adicionar uma greatsword

Copie o `id` principal da resposta como ID do item de inventário da greatsword. Substitua o item `3` abaixo se necessário.

```bash
curl --request POST --url 'http://localhost:8080/api/characters/1/inventory-items' --header 'Content-Type: application/json' --data-raw '{"externalId":"greatsword","quantity":1}'
```

### 8. Equipar a greatsword e mostrar a troca automática

Esperado: `200`. A greatsword ocupa duas mãos; por isso, a API desequipa a longsword e o shield na mesma transação.

```bash
curl --request PUT --url 'http://localhost:8080/api/characters/1/inventory-items/3/equipped' --header 'Content-Type: application/json' --data-raw '{"equipped":true}'
```

### 9. Conferir o inventário

Esperado: longsword com `equipped: false`, shield com `equipped: false` e greatsword com `equipped: true`.

```bash
curl --request GET --url 'http://localhost:8080/api/characters/1/inventory-items'
```

### 10. Exportar o personagem

Esperado: `200`, um JSON com o personagem e o inventário, além do cabeçalho `Content-Disposition: attachment; filename="character-1.json"`. O Bruno ou Postman pode apenas exibir o JSON, sem salvar um arquivo automaticamente. Para salvar pelo terminal, use o segundo comando e substitua os dois números `1` se necessário.

```bash
curl --request GET --url 'http://localhost:8080/api/characters/1/export'
```

```bash
curl --request GET --url 'http://localhost:8080/api/characters/1/export' --output character-1.json
```

## Demais rotas

As requisições abaixo completam a lista de rotas. Troque os IDs do personagem e dos itens pelos valores retornados nas suas requisições.

### Catálogo

```bash
curl --request GET --url 'http://localhost:8080/api/dnd/races'
```

```bash
curl --request GET --url 'http://localhost:8080/api/dnd/races/elf'
```

```bash
curl --request GET --url 'http://localhost:8080/api/dnd/classes'
```

```bash
curl --request GET --url 'http://localhost:8080/api/dnd/classes/fighter'
```

```bash
curl --request GET --url 'http://localhost:8080/api/dnd/equipment'
```

```bash
curl --request GET --url 'http://localhost:8080/api/dnd/equipment?name=longsword&category=weapon'
```

```bash
curl --request GET --url 'http://localhost:8080/api/dnd/equipment/longsword'
```

### Personagens

```bash
curl --request GET --url 'http://localhost:8080/api/characters'
```

```bash
curl --request GET --url 'http://localhost:8080/api/characters/1'
```

A atualização substitui todos os campos editáveis do personagem; por isso, envie o corpo completo:

```bash
curl --request PUT --url 'http://localhost:8080/api/characters/1' --header 'Content-Type: application/json' --data-raw '{"name":"Herói Atualizado","race":"Elf","characterClass":"Fighter","level":2,"strength":16,"dexterity":12,"constitution":14,"intelligence":10,"wisdom":11,"charisma":10}'
```

Exclua o personagem somente depois de demonstrar o inventário e a exportação:

```bash
curl --request DELETE --url 'http://localhost:8080/api/characters/1'
```

### Inventário

Adicionar novamente o mesmo `externalId` aumenta `quantity` no item de inventário existente e retorna `200`:

```bash
curl --request POST --url 'http://localhost:8080/api/characters/1/inventory-items' --header 'Content-Type: application/json' --data-raw '{"externalId":"longsword","quantity":2}'
```

Definir a quantidade possuída do item de inventário `1`:

```bash
curl --request PUT --url 'http://localhost:8080/api/characters/1/inventory-items/1/quantity' --header 'Content-Type: application/json' --data-raw '{"quantity":2}'
```

Desequipar o item de inventário `3`:

```bash
curl --request PUT --url 'http://localhost:8080/api/characters/1/inventory-items/3/equipped' --header 'Content-Type: application/json' --data-raw '{"equipped":false}'
```

Excluir o item de inventário `1`:

```bash
curl --request DELETE --url 'http://localhost:8080/api/characters/1/inventory-items/1'
```

A rota `/equipped-quantity` não existe. `quantity` é a quantidade possuída; `equipped` indica, com um valor booleano, se esse tipo de item está em uso.
