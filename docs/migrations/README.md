# Migrações manuais do PostgreSQL

O projeto usa `spring.jpa.hibernate.ddl-auto=update`. O Hibernate cria tabelas e colunas novas, mas **não remove colunas**. Quando uma coluna sai da entidade, a remoção no banco é feita por um script desta pasta.

## 2026-12-02 — Remoção da quantidade do inventário

Script: [`2026-12-02-remove-inventory-quantity.sql`](2026-12-02-remove-inventory-quantity.sql).

### Por que é necessária

A entidade `InventoryItem` não tem mais `quantity`. Em bancos criados antes desta mudança, a coluna `inventory_items.quantity` continua `NOT NULL` sem valor padrão. Sem a migração, toda nova inserção de item falha com violação de `NOT NULL`, e a API responde `409` com `Data conflict; retry the request`.

O script também remove `equipped_quantity`, que está sem uso desde a revisão da SPEC-06 em 2026-12-01.

### O que acontece com os dados

- Cada linha de `inventory_items` já representa um único par personagem/equipamento, garantido pela restrição única `(character_id, equipment_id)`. Uma linha com `quantity > 1` passa a representar uma única entrada.
- Nenhuma linha é apagada. `characters`, `equipment` e a coluna `equipped` não são alterados.
- O total possuído registrado em `quantity` é **descartado**. Faça o backup do passo 2 se quiser guardar esse valor.
- O script é idempotente: pode ser executado de novo e não falha em bancos novos, nos quais a coluna nunca existiu.

### Procedimento (Docker Compose do projeto)

Execute os comandos na raiz do repositório da API. Se o PostgreSQL rodar em outro container ou servidor, troque `docker compose exec -T postgres` pelo acesso correspondente ao `psql`/`pg_dump`.

1. **Pare a aplicação Spring.** A versão anterior ainda grava `quantity` e falharia depois da remoção da coluna.
2. **Faça o backup** da tabela:

   ```bash
   docker compose exec -T postgres pg_dump -U postgres -d d20codex -t inventory_items > inventory_items-backup.sql
   ```

3. **Confira os dados** antes da mudança (opcional). O primeiro número mostra quantas entradas tinham mais de uma unidade. O segundo deve ser `0`:

   ```bash
   docker compose exec -T postgres psql -U postgres -d d20codex -c "select count(*) filter (where quantity > 1) as multiple_units, count(*) - count(distinct (character_id, equipment_id)) as duplicated_pairs from inventory_items;"
   ```

4. **Execute o script:**

   ```bash
   docker compose exec -T postgres psql -U postgres -d d20codex -v ON_ERROR_STOP=1 < docs/migrations/2026-12-02-remove-inventory-quantity.sql
   ```

   No Windows (PowerShell):

   ```powershell
   Get-Content docs/migrations/2026-12-02-remove-inventory-quantity.sql | docker compose exec -T postgres psql -U postgres -d d20codex -v ON_ERROR_STOP=1
   ```

5. **Verifique** que as colunas saíram. A consulta deve retornar zero linhas:

   ```bash
   docker compose exec -T postgres psql -U postgres -d d20codex -c "select column_name from information_schema.columns where table_name = 'inventory_items' and column_name in ('quantity', 'equipped_quantity');"
   ```

6. **Inicie a nova versão** da aplicação e adicione um item para confirmar que as inserções funcionam.

### Reversão

Para voltar à versão anterior da aplicação, recrie a coluna com uma unidade por entrada antes de iniciá-la:

```sql
ALTER TABLE inventory_items ADD COLUMN IF NOT EXISTS quantity integer NOT NULL DEFAULT 1;
```

Os totais anteriores só podem ser recuperados a partir do backup do passo 2.
