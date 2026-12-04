package br.edu.ifsul.d20codex.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifsul.d20codex.dto.AddInventoryItemRequest;
import br.edu.ifsul.d20codex.dto.EquipmentArmorClassResponse;
import br.edu.ifsul.d20codex.dto.EquipmentDetail;
import br.edu.ifsul.d20codex.dto.EquipmentResponse;
import br.edu.ifsul.d20codex.dto.InventoryItemResponse;
import br.edu.ifsul.d20codex.exception.ExternalIntegrationException;
import br.edu.ifsul.d20codex.exception.InventoryConflictException;
import br.edu.ifsul.d20codex.exception.ResourceNotFoundException;
import br.edu.ifsul.d20codex.model.Character;
import br.edu.ifsul.d20codex.model.Equipment;
import br.edu.ifsul.d20codex.model.InventoryItem;
import br.edu.ifsul.d20codex.repository.CharacterRepository;
import br.edu.ifsul.d20codex.repository.EquipmentRepository;
import br.edu.ifsul.d20codex.repository.InventoryItemRepository;

@Service
public class InventoryService {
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

    @Transactional(readOnly = true)
    public EquipmentArmorClassResponse findEquipmentArmorClass(Long characterId) {
        int dexterityModifier = Math.floorDiv(findCharacter(characterId).getDexterity() - 10, 2);
        int base = 10;
        String armorName = null;
        int shieldBonus = 0;
        String shieldName = null;
        for (InventoryItem item : inventoryItemRepository.findByCharacterId(characterId)) {
            Equipment equipment = item.getEquipment();
            if (!item.isEquipped() || !"Armor".equalsIgnoreCase(equipment.getCategory())) {
                continue;
            }
            EquipmentDetail detail = dndCatalogService.findEquipmentByIndex(equipment.getExternalId());
            EquipmentDetail.ArmorClass armorClass = detail.armorClass();
            if (armorClass == null) {
                throw new ExternalIntegrationException("Armor class data is missing for " + equipment.getName());
            }
            if ("Shield".equalsIgnoreCase(detail.armorCategory())) {
                shieldBonus = armorClass.base();
                shieldName = equipment.getName();
            } else {
                base = armorClass.base();
                armorName = equipment.getName();
                dexterityModifier = applyArmorDexterityLimit(dexterityModifier, armorClass);
            }
        }
        return new EquipmentArmorClassResponse(base + dexterityModifier + shieldBonus, base, armorName,
                dexterityModifier, shieldBonus, shieldName);
    }

    private int applyArmorDexterityLimit(int modifier, EquipmentDetail.ArmorClass armorClass) {
        if (!armorClass.dexterityBonus()) {
            return 0;
        }
        return armorClass.maxBonus() == null ? modifier : Math.min(modifier, armorClass.maxBonus());
    }

    @Transactional
    public InventoryItemResponse addInventoryItem(Long characterId, AddInventoryItemRequest request) {
        Character character = lockCharacter(characterId);
        Equipment equipment = equipmentRepository.findByExternalId(request.externalId())
                .orElseGet(() -> createEquipment(request.externalId()));
        if (inventoryItemRepository.findByCharacterIdAndEquipmentId(characterId, equipment.getId()).isPresent()) {
            throw new InventoryConflictException("Equipment already in inventory: " + request.externalId());
        }
        return toResponse(inventoryItemRepository.save(new InventoryItem(character, equipment)));
    }

    @Transactional
    public InventoryItemResponse updateEquipped(Long characterId, Long itemId, boolean equipped) {
        lockCharacter(characterId);
        InventoryItem item = findItem(characterId, itemId);
        if (equipped) {
            validateEquipmentUse(characterId, item);
        }
        item.setEquipped(equipped);
        return toResponse(item);
    }

    @Transactional
    public void deleteInventoryItem(Long characterId, Long itemId) {
        lockCharacter(characterId);
        inventoryItemRepository.delete(findItem(characterId, itemId));
    }

    private Equipment createEquipment(String externalId) {
        EquipmentDetail equipment = dndCatalogService.findEquipmentByIndex(externalId);
        return equipmentRepository.saveAndFlush(new Equipment(externalId, equipment.name(), equipment.category(),
                equipment.armorCategory(), equipment.twoHanded()));
    }

    private Character lockCharacter(Long characterId) {
        return characterRepository.findByIdForUpdate(characterId)
                .orElseThrow(() -> new ResourceNotFoundException("Character not found: " + characterId));
    }

    private void validateEquipmentUse(Long characterId, InventoryItem target) {
        Equipment targetEquipment = target.getEquipment();
        loadEquipmentRules(targetEquipment);
        int occupiedHands = countOccupiedHands(targetEquipment);
        int equippedShields = isShield(targetEquipment) ? 1 : 0;
        List<InventoryItem> inventory = inventoryItemRepository.findByCharacterId(characterId);
        for (InventoryItem other : inventory) {
            if (other.getId().equals(target.getId()) || !other.isEquipped()) {
                continue;
            }
            Equipment equipment = other.getEquipment();
            loadEquipmentRules(equipment);
            if (isArmorSuit(targetEquipment) && isArmorSuit(equipment)) {
                other.setEquipped(false);
                continue;
            }
            occupiedHands += countOccupiedHands(equipment);
            if (isShield(equipment)) { equippedShields++; }
        }
        if ("Weapon".equalsIgnoreCase(targetEquipment.getCategory()) && occupiedHands > 2) {
            for (InventoryItem other : inventory) {
                if (other.getId().equals(target.getId()) || !other.isEquipped()) {
                    continue;
                }
                Equipment equipment = other.getEquipment();
                if ("Weapon".equalsIgnoreCase(equipment.getCategory())
                        || Boolean.TRUE.equals(targetEquipment.getTwoHanded()) && isShield(equipment)) {
                    other.setEquipped(false);
                    occupiedHands -= countOccupiedHands(equipment);
                    if (isShield(equipment)) { equippedShields--; }
                }
            }
        }
        if (equippedShields > 1) {
            throw new InventoryConflictException("Only one shield can be equipped");
        }
        if (occupiedHands > 2) {
            throw new InventoryConflictException("Not enough free hands to equip " + targetEquipment.getName());
        }
    }

    private void loadEquipmentRules(Equipment equipment) {
        boolean missingArmorCategory = "Armor".equalsIgnoreCase(equipment.getCategory())
                && equipment.getArmorCategory() == null;
        boolean missingWeaponProperties = "Weapon".equalsIgnoreCase(equipment.getCategory())
                && equipment.getTwoHanded() == null;
        if (missingArmorCategory || missingWeaponProperties) {
            EquipmentDetail detail = dndCatalogService.findEquipmentByIndex(equipment.getExternalId());
            equipment.updateRules(detail.armorCategory(), detail.twoHanded());
        }
    }

    private int countOccupiedHands(Equipment equipment) {
        if ("Weapon".equalsIgnoreCase(equipment.getCategory())) {
            return Boolean.TRUE.equals(equipment.getTwoHanded()) ? 2 : 1;
        }
        return isShield(equipment) ? 1 : 0;
    }

    private boolean isShield(Equipment equipment) {
        return "Shield".equalsIgnoreCase(equipment.getArmorCategory());
    }

    private boolean isArmorSuit(Equipment equipment) {
        return "Armor".equalsIgnoreCase(equipment.getCategory()) && !isShield(equipment);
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
                item.isEquipped());
    }
}
