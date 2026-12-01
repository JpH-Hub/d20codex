package br.edu.ifsul.d20codex.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.edu.ifsul.d20codex.dto.AddInventoryItemRequest;
import br.edu.ifsul.d20codex.dto.InventoryItemResponse;
import br.edu.ifsul.d20codex.dto.UpdateEquippedRequest;
import br.edu.ifsul.d20codex.dto.UpdateEquippedQuantityRequest;
import br.edu.ifsul.d20codex.dto.UpdateQuantityRequest;
import br.edu.ifsul.d20codex.service.InventoryService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/characters/{characterId}/inventory-items")
public class InventoryController {
    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) { this.inventoryService = inventoryService; }

    @GetMapping
    public List<InventoryItemResponse> findInventory(@PathVariable Long characterId) {
        return inventoryService.findInventory(characterId);
    }

    @PostMapping
    public ResponseEntity<InventoryItemResponse> addInventoryItem(@PathVariable Long characterId,
            @Valid @RequestBody AddInventoryItemRequest request) {
        InventoryService.AdditionResult result = inventoryService.addInventoryItem(characterId, request);
        return ResponseEntity.status(result.created() ? 201 : 200).body(result.item());
    }

    @PutMapping("/{itemId}/quantity")
    public InventoryItemResponse updateQuantity(@PathVariable Long characterId, @PathVariable Long itemId,
            @Valid @RequestBody UpdateQuantityRequest request) {
        return inventoryService.updateQuantity(characterId, itemId, request.quantity());
    }

    @PutMapping("/{itemId}/equipped")
    public InventoryItemResponse updateEquipped(@PathVariable Long characterId, @PathVariable Long itemId,
            @Valid @RequestBody UpdateEquippedRequest request) {
        return inventoryService.updateEquipped(characterId, itemId, request.equipped());
    }

    @PutMapping("/{itemId}/equipped-quantity")
    public InventoryItemResponse updateEquippedQuantity(@PathVariable Long characterId, @PathVariable Long itemId,
            @Valid @RequestBody UpdateEquippedQuantityRequest request) {
        return inventoryService.updateEquippedQuantity(characterId, itemId, request.equippedQuantity());
    }

    @DeleteMapping("/{itemId}")
    public ResponseEntity<Void> deleteInventoryItem(@PathVariable Long characterId, @PathVariable Long itemId) {
        inventoryService.deleteInventoryItem(characterId, itemId);
        return ResponseEntity.noContent().build();
    }
}
