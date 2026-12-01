package br.edu.ifsul.d20codex.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifsul.d20codex.dto.AddInventoryItemRequest;
import br.edu.ifsul.d20codex.dto.EquipmentResponse;
import br.edu.ifsul.d20codex.dto.InventoryItemResponse;
import br.edu.ifsul.d20codex.exception.InvalidInventoryRequestException;
import br.edu.ifsul.d20codex.exception.ResourceNotFoundException;
import br.edu.ifsul.d20codex.model.Character;
import br.edu.ifsul.d20codex.model.Equipment;
import br.edu.ifsul.d20codex.model.InventoryItem;
import br.edu.ifsul.d20codex.repository.CharacterRepository;
import br.edu.ifsul.d20codex.repository.EquipmentRepository;
import br.edu.ifsul.d20codex.repository.InventoryItemRepository;

@Service
public class InventoryService {
    public record AdditionResult(InventoryItemResponse item, boolean created) {}

    private final CharacterRepository characterRepository;
    private final EquipmentRepository equipmentRepository;
    private final InventoryItemRepository inventoryItemRepository;
    private final DndCatalogService dndCatalogService;

    public InventoryService(CharacterRepository characterRepository, EquipmentRepository equipmentRepository,
            InventoryItemRepository inventoryItemRepository, DndCatalogService dndCatalogService) {
        this.characterRepository = characterRepository;
        this.equipmentRepository = equipmentRepository;
        this.inventoryItemRepository = inventoryItemRepository;
        this.dndCatalogService = dndCatalogService;
    }

    @Transactional(readOnly = true)
    public List<InventoryItemResponse> findInventory(Long characterId) {
        findCharacter(characterId);
        List<InventoryItemResponse> responses = new ArrayList<>();
        for (InventoryItem item : inventoryItemRepository.findByCharacterId(characterId)) {
            responses.add(toResponse(item));
        }
        return responses;
    }

    @Transactional
    public AdditionResult addInventoryItem(Long characterId, AddInventoryItemRequest request) {
        Character character = characterRepository.findByIdForUpdate(characterId)
                .orElseThrow(() -> new ResourceNotFoundException("Character not found: " + characterId));
        Equipment equipment = equipmentRepository.findByExternalId(request.externalId())
                .orElseGet(() -> createEquipment(request.externalId()));
        InventoryItem item = inventoryItemRepository.findByCharacterIdAndEquipmentId(characterId, equipment.getId())
                .orElse(null);
        if (item != null) {
            if (item.getQuantity() > Integer.MAX_VALUE - request.quantity()) {
                throw new InvalidInventoryRequestException("Quantity is too large");
            }
            item.addQuantity(request.quantity());
            return new AdditionResult(toResponse(item), false);
        }
        InventoryItem created = inventoryItemRepository.save(new InventoryItem(character, equipment, request.quantity()));
        return new AdditionResult(toResponse(created), true);
    }

    @Transactional
    public InventoryItemResponse updateQuantity(Long characterId, Long itemId, int quantity) {
        InventoryItem item = findItem(characterId, itemId);
        item.setQuantity(quantity);
        return toResponse(item);
    }

    @Transactional
    public InventoryItemResponse updateEquipped(Long characterId, Long itemId, boolean equipped) {
        InventoryItem item = findItem(characterId, itemId);
        item.setEquipped(equipped);
        return toResponse(item);
    }

    @Transactional
    public void deleteInventoryItem(Long characterId, Long itemId) {
        inventoryItemRepository.delete(findItem(characterId, itemId));
    }

    private Equipment createEquipment(String externalId) {
        var equipment = dndCatalogService.findEquipmentByIndex(externalId);
        return equipmentRepository.saveAndFlush(new Equipment(externalId, equipment.name(), equipment.category()));
    }

    private Character findCharacter(Long characterId) {
        return characterRepository.findById(characterId)
                .orElseThrow(() -> new ResourceNotFoundException("Character not found: " + characterId));
    }

    private InventoryItem findItem(Long characterId, Long itemId) {
        return inventoryItemRepository.findByIdAndCharacterId(itemId, characterId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory item not found: " + itemId));
    }

    private InventoryItemResponse toResponse(InventoryItem item) {
        Equipment equipment = item.getEquipment();
        return new InventoryItemResponse(item.getId(), new EquipmentResponse(equipment.getId(),
                equipment.getExternalId(), equipment.getName(), equipment.getCategory()),
                item.getQuantity(), item.isEquipped());
    }
}
