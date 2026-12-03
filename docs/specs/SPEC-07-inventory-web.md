# SPEC-07 — Character sheet, inventory and equipment in the web app

## Status and dependencies

EM IMPLEMENTAÇÃO. SPEC-05 and the Spring API endpoints from SPECs 03, 04 and 06 are complete. The Angular implementation belongs to `d20codex-web`.

## Goal

Let a user open a character sheet, inspect equipment, manage inventory and download the updated sheet through the Angular app.

## Scope

1. Open a character from the list in a dedicated sheet view through an explicit "Abrir ficha" button labelled with the character name. Show name, race, class, level, six ability scores, owned inventory and equipped state. Handle loading, empty inventory and errors.
2. Search the equipment catalog by name; an empty search lists every entry. Select an entry to expand, directly below it, a panel that shows the fields currently supplied by `GET /api/dnd/equipment/{index}`: category, armor category, two-handed use, weight and description when available.
3. Add the selected equipment to the open character using its catalog `index` as `externalId`. Show errors, including the `409` returned when the equipment is already in the inventory, and refresh the inventory after success.
4. Show the inventory grouped by `equipment.category` into weapons, armor and shields, and other items, with the boolean `equipped` state (stored or equipped) of each item. Allow equipping or unequipping by numeric inventory item ID. The inventory has no quantity. Refresh the entire inventory after each mutation because equipping may automatically unequip another item.
5. Download `GET /api/characters/{id}/export` as JSON, using the server filename when accessible or `character-{id}.json` otherwise.
6. Show useful messages for validation, missing resources, rule conflicts and external API failures. Keep the Spring API responsible for all equipment rules.

## Contract and architecture

- Angular calls the Spring API directly through its existing HTTP service. It never calls the public D&D API or database directly.
- `externalId` identifies catalog equipment; the numeric inventory item ID identifies a character's inventory entry.
- Relevant Spring endpoints: `GET /api/characters/{id}`, `GET/POST /api/characters/{id}/inventory-items`, `PUT /api/characters/{id}/inventory-items/{itemId}/equipped`, `GET /api/dnd/equipment`, `GET /api/dnd/equipment/{index}`, `GET /api/characters/{id}/export`.
- Keep state local to the sheet and catalog components. Reuse the existing service and components. Add no dependency.

## Out of scope

Login, character editing/deletion, inventory item deletion, additional D&D rules, new equipment fields, PDF and browser persistence.

## Acceptance checks

- [x] A user can create a character, open the sheet, inspect an equipment detail, add it, equip it and download updated JSON through Angular → Spring → PostgreSQL.
- [x] The sheet shows every character attribute and the current inventory with each item's equipped state.
- [x] Equipment detail shows only fields supplied by the current Spring endpoint and handles unavailable data gracefully.
- [x] Equipping refreshes the full inventory so automatic swaps are visible.
- [x] Validation and API failures have visible feedback; loading and empty states are clear.
- [x] Focused Angular tests cover HTTP contracts and the main interaction; Angular build and tests pass.
- [ ] The project owner reviews the implementation before this SPEC is marked CONCLUÍDA.

## History

| Date | Change |
| --- | --- |
| 2026-12-01 | Initial approved proposal for inventory and export. |
| 2026-12-02 | Updated after the owner's approval to implement SPEC-07: direct Spring calls, boolean equipped state, automatic swap, character sheet and equipment detail replace obsolete BFF and equipped-quantity contract. |
| 2026-12-02 | Angular implementation and local flow verified: nine frontend tests, Angular build, Gradle tests, and browser download with equipped inventory. Awaiting owner review. |
| 2026-12-02 | Inventory quantity removed after the owner's approval: no quantity input or update button; adding equipment already in the inventory shows the API `409` message. |
| 2026-12-02 | Usability fixes after real use: explicit open-sheet button, inventory grouped by category, catalog details and add action expanded below the chosen item, and inventory refresh after the API's automatic armor swap. |
