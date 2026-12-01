package br.edu.ifsul.d20codex.dto;

public record InventoryItemResponse(Long id, EquipmentResponse equipment, int quantity,
        int equippedQuantity, boolean equipped) {}
