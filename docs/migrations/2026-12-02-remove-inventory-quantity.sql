-- Removes the legacy quantity columns from inventory_items.
-- The unique (character_id, equipment_id) constraint already keeps one row per character and equipment,
-- so each existing row becomes a single entry. No character, equipment, inventory row or equipped state is deleted.
-- Idempotent: safe to run again and on databases created after the column was removed.
BEGIN;

ALTER TABLE IF EXISTS inventory_items DROP COLUMN IF EXISTS quantity;
-- Unused since the SPEC-06 revision of 2026-12-01.
ALTER TABLE IF EXISTS inventory_items DROP COLUMN IF EXISTS equipped_quantity;

COMMIT;
