# API requests for the presentation

The commands below contain the complete URL, method, headers and body. Copy one `curl` command into Postman's import field, or copy its method, URL and JSON body into Bruno. The default address on a newly started machine is `http://localhost:8080`. If you intentionally start the API on port 8081, replace `8080` with `8081` in each command.

**IDs are examples, not guarantees.** In the commands below, character `1` owns inventory items `1` (longsword), `2` (shield) and `3` (greatsword). After each `POST`, read the top-level `id` in the response and replace the corresponding number in the later URLs. The nested `equipment.id` identifies the shared equipment record; it is **not** the `{itemId}` used by inventory routes. Even after deleting rows, PostgreSQL may assign a higher ID to the next row.

## Short presentation flow

Run these in order. The catalog request is optional if time is short. The API needs the PostgreSQL container and the Spring application running first; see [README.md](../README.md#start-on-another-machine).

### 1. Find an equipment index (optional)

The `index` returned by the catalog is the `externalId` used to add the item.

```bash
curl --request GET --url 'http://localhost:8080/api/dnd/equipment?name=longsword'
```

### 2. Create a character

Expected: `201`. Copy the response's top-level `id`. Replace `1` in all later character URLs if it differs.

```bash
curl --request POST --url 'http://localhost:8080/api/characters' --header 'Content-Type: application/json' --data-raw '{"name":"Presentation Hero","race":"Elf","characterClass":"Fighter","level":1,"strength":16,"dexterity":12,"constitution":14,"intelligence":10,"wisdom":11,"charisma":10}'
```

### 3. Add a longsword

Expected: `201` when this item is new to the character. Copy the response's top-level `id` as the longsword inventory item ID. Replace item `1` below if needed.

```bash
curl --request POST --url 'http://localhost:8080/api/characters/1/inventory-items' --header 'Content-Type: application/json' --data-raw '{"externalId":"longsword","quantity":1}'
```

### 4. Equip the longsword

Expected: `200`, `equipped: true`.

```bash
curl --request PUT --url 'http://localhost:8080/api/characters/1/inventory-items/1/equipped' --header 'Content-Type: application/json' --data-raw '{"equipped":true}'
```

### 5. Add a shield

Copy the response's top-level `id` as the shield inventory item ID. Replace item `2` below if needed.

```bash
curl --request POST --url 'http://localhost:8080/api/characters/1/inventory-items' --header 'Content-Type: application/json' --data-raw '{"externalId":"shield","quantity":1}'
```

### 6. Equip the shield

Expected: `200`. The longsword and shield now occupy both hands.

```bash
curl --request PUT --url 'http://localhost:8080/api/characters/1/inventory-items/2/equipped' --header 'Content-Type: application/json' --data-raw '{"equipped":true}'
```

### 7. Add a greatsword

Copy the response's top-level `id` as the greatsword inventory item ID. Replace item `3` below if needed.

```bash
curl --request POST --url 'http://localhost:8080/api/characters/1/inventory-items' --header 'Content-Type: application/json' --data-raw '{"externalId":"greatsword","quantity":1}'
```

### 8. Equip the greatsword and show automatic swapping

Expected: `200`. A greatsword uses two hands, so the API unequips the longsword and shield in the same transaction.

```bash
curl --request PUT --url 'http://localhost:8080/api/characters/1/inventory-items/3/equipped' --header 'Content-Type: application/json' --data-raw '{"equipped":true}'
```

### 9. Check the inventory

Expected: longsword `equipped: false`, shield `equipped: false`, greatsword `equipped: true`.

```bash
curl --request GET --url 'http://localhost:8080/api/characters/1/inventory-items'
```

### 10. Export the character

Expected: `200`, a JSON body with the character and its inventory, and `Content-Disposition: attachment; filename="character-1.json"`. An API client may display the JSON without saving a file automatically. To save it from a terminal, use the second command (replace both `1`s if necessary).

```bash
curl --request GET --url 'http://localhost:8080/api/characters/1/export'
```

```bash
curl --request GET --url 'http://localhost:8080/api/characters/1/export' --output character-1.json
```

## Remaining routes

These complete the API reference. Change character and inventory item IDs to values actually returned by your requests.

### Catalog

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

### Characters

```bash
curl --request GET --url 'http://localhost:8080/api/characters'
```

```bash
curl --request GET --url 'http://localhost:8080/api/characters/1'
```

The update replaces all editable character fields, so send the complete body:

```bash
curl --request PUT --url 'http://localhost:8080/api/characters/1' --header 'Content-Type: application/json' --data-raw '{"name":"Presentation Hero Updated","race":"Elf","characterClass":"Fighter","level":2,"strength":16,"dexterity":12,"constitution":14,"intelligence":10,"wisdom":11,"charisma":10}'
```

Delete the character only after finishing the inventory and export demonstration:

```bash
curl --request DELETE --url 'http://localhost:8080/api/characters/1'
```

### Inventory

Adding the same `externalId` again increases `quantity` on the existing inventory item and returns `200`:

```bash
curl --request POST --url 'http://localhost:8080/api/characters/1/inventory-items' --header 'Content-Type: application/json' --data-raw '{"externalId":"longsword","quantity":2}'
```

Set the owned quantity of inventory item `1`:

```bash
curl --request PUT --url 'http://localhost:8080/api/characters/1/inventory-items/1/quantity' --header 'Content-Type: application/json' --data-raw '{"quantity":2}'
```

Unequip inventory item `3`:

```bash
curl --request PUT --url 'http://localhost:8080/api/characters/1/inventory-items/3/equipped' --header 'Content-Type: application/json' --data-raw '{"equipped":false}'
```

Delete inventory item `1`:

```bash
curl --request DELETE --url 'http://localhost:8080/api/characters/1/inventory-items/1'
```

There is no `/equipped-quantity` route. `quantity` is the amount owned; `equipped` is a boolean state for one item type.
