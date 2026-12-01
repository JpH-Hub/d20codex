package br.edu.ifsul.d20codex;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import br.edu.ifsul.d20codex.dto.EquipmentDetail;
import br.edu.ifsul.d20codex.exception.InvalidInventoryRequestException;
import br.edu.ifsul.d20codex.exception.InventoryConflictException;
import br.edu.ifsul.d20codex.model.Character;
import br.edu.ifsul.d20codex.model.Equipment;
import br.edu.ifsul.d20codex.model.InventoryItem;
import br.edu.ifsul.d20codex.repository.CharacterRepository;
import br.edu.ifsul.d20codex.repository.EquipmentRepository;
import br.edu.ifsul.d20codex.repository.InventoryItemRepository;
import br.edu.ifsul.d20codex.service.DndCatalogService;
import br.edu.ifsul.d20codex.service.InventoryService;

class EquipmentUseTests {
    private final CharacterRepository characters = mock(CharacterRepository.class);
    private final InventoryItemRepository items = mock(InventoryItemRepository.class);
    private final DndCatalogService catalog = mock(DndCatalogService.class);
    private final InventoryService service = new InventoryService(characters, mock(EquipmentRepository.class), items, catalog);
    private final Character character = new Character("Aria", "Elf", "Fighter", 1, 10, 10, 10, 10, 10, 10);
    private final List<InventoryItem> inventory = new ArrayList<>();

    @BeforeEach
    void setUp() {
        when(characters.findByIdForUpdate(1L)).thenReturn(Optional.of(character));
        when(items.findByCharacterId(1L)).thenAnswer(invocation -> List.copyOf(inventory));
    }

    @Test
    void allowsTwoIdenticalSwordsButRejectsThreeAndPreservesBooleanCompatibility() {
        InventoryItem sword = addItem("shortsword", "Weapon", null, false, 3);

        assertEquals(2, service.updateEquippedQuantity(1L, sword.getId(), 2).equippedQuantity());
        assertThrows(InventoryConflictException.class, () -> service.updateEquippedQuantity(1L, sword.getId(), 3));
        assertEquals(2, service.updateEquipped(1L, sword.getId(), true).equippedQuantity());
        assertThrows(InvalidInventoryRequestException.class, () -> service.updateQuantity(1L, sword.getId(), 1));
        assertFalse(service.updateEquipped(1L, sword.getId(), false).equipped());
        assertEquals(0, sword.getEquippedQuantity());
    }

    @Test
    void rejectsThirdWeaponAndSecondShield() {
        InventoryItem first = addItem("shortsword", "Weapon", null, false, 1);
        InventoryItem second = addItem("dagger", "Weapon", null, false, 1);
        InventoryItem third = addItem("longsword", "Weapon", null, false, 1);
        InventoryItem shield = addItem("shield", "Armor", "Shield", false, 1);
        InventoryItem otherShield = addItem("other-shield", "Armor", "Shield", false, 1);

        service.updateEquippedQuantity(1L, first.getId(), 1);
        service.updateEquippedQuantity(1L, second.getId(), 1);
        assertThrows(InventoryConflictException.class, () -> service.updateEquippedQuantity(1L, third.getId(), 1));
        assertEquals(0, third.getEquippedQuantity());
        service.updateEquippedQuantity(1L, second.getId(), 0);
        service.updateEquippedQuantity(1L, shield.getId(), 1);
        service.updateEquippedQuantity(1L, first.getId(), 0);
        assertThrows(InventoryConflictException.class, () -> service.updateEquippedQuantity(1L, otherShield.getId(), 1));
    }

    @Test
    void rejectsTwoHandedWeaponWithShieldAndSecondArmorSuit() {
        InventoryItem greatsword = addItem("greatsword", "Weapon", null, true, 1);
        InventoryItem shield = addItem("shield", "Armor", "Shield", false, 1);
        InventoryItem chainMail = addItem("chain-mail", "Armor", "Heavy", false, 1);
        InventoryItem leatherArmor = addItem("leather-armor", "Armor", "Light", false, 1);

        service.updateEquippedQuantity(1L, greatsword.getId(), 1);
        assertThrows(InventoryConflictException.class, () -> service.updateEquippedQuantity(1L, shield.getId(), 1));
        service.updateEquippedQuantity(1L, greatsword.getId(), 0);
        service.updateEquippedQuantity(1L, shield.getId(), 1);
        service.updateEquippedQuantity(1L, chainMail.getId(), 1);
        assertThrows(InventoryConflictException.class, () -> service.updateEquippedQuantity(1L, leatherArmor.getId(), 1));
    }

    @Test
    void loadsMissingRulesForExistingEquipmentAndReadsLegacyEquippedState() {
        InventoryItem greatsword = addItem("greatsword", "Weapon", null, null, 1);
        when(catalog.findEquipmentByIndex("greatsword")).thenReturn(
                new EquipmentDetail("greatsword", "Greatsword", "Weapon", null, true, null, null));
        ReflectionTestUtils.setField(greatsword, "equippedQuantity", null);
        ReflectionTestUtils.setField(greatsword, "equipped", true);

        assertEquals(1, greatsword.getEquippedQuantity());
        assertTrue(service.updateEquipped(1L, greatsword.getId(), true).equipped());
        service.updateEquippedQuantity(1L, greatsword.getId(), 0);
        verify(catalog).findEquipmentByIndex("greatsword");
    }

    private InventoryItem addItem(String index, String category, String armorCategory, Boolean twoHanded, int quantity) {
        Equipment equipment = new Equipment(index, index, category, armorCategory, twoHanded);
        ReflectionTestUtils.setField(equipment, "id", (long) inventory.size() + 1);
        InventoryItem item = new InventoryItem(character, equipment, quantity);
        ReflectionTestUtils.setField(item, "id", (long) inventory.size() + 1);
        inventory.add(item);
        when(items.findByIdAndCharacterId(item.getId(), 1L)).thenReturn(Optional.of(item));
        return item;
    }
}
