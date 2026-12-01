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
    void equipsOneUnitFromAStackAndAllowsUnequipping() {
        InventoryItem sword = addItem("shortsword", "Weapon", null, false, 3);

        assertTrue(service.updateEquipped(1L, sword.getId(), true).equipped());
        assertTrue(service.updateEquipped(1L, sword.getId(), true).equipped());
        assertEquals(1, service.updateQuantity(1L, sword.getId(), 1).quantity());
        assertFalse(service.updateEquipped(1L, sword.getId(), false).equipped());
        assertFalse(sword.isEquipped());
    }

    @Test
    void replacesTwoWeaponsAndRejectsSecondShield() {
        InventoryItem first = addItem("shortsword", "Weapon", null, false, 1);
        InventoryItem second = addItem("dagger", "Weapon", null, false, 1);
        InventoryItem third = addItem("longsword", "Weapon", null, false, 1);
        InventoryItem shield = addItem("shield", "Armor", "Shield", false, 1);
        InventoryItem otherShield = addItem("other-shield", "Armor", "Shield", false, 1);

        service.updateEquipped(1L, first.getId(), true);
        service.updateEquipped(1L, second.getId(), true);
        assertTrue(service.updateEquipped(1L, third.getId(), true).equipped());
        assertFalse(first.isEquipped());
        assertFalse(second.isEquipped());
        service.updateEquipped(1L, third.getId(), false);
        service.updateEquipped(1L, first.getId(), true);
        service.updateEquipped(1L, shield.getId(), true);
        service.updateEquipped(1L, first.getId(), false);
        assertThrows(InventoryConflictException.class, () -> service.updateEquipped(1L, otherShield.getId(), true));
    }

    @Test
    void replacesWeaponAndShieldWithTwoHandedWeaponAndRejectsSecondArmorSuit() {
        InventoryItem sword = addItem("longsword", "Weapon", null, false, 1);
        InventoryItem greatsword = addItem("greatsword", "Weapon", null, true, 1);
        InventoryItem shield = addItem("shield", "Armor", "Shield", false, 1);
        InventoryItem chainMail = addItem("chain-mail", "Armor", "Heavy", false, 1);
        InventoryItem leatherArmor = addItem("leather-armor", "Armor", "Light", false, 1);

        service.updateEquipped(1L, sword.getId(), true);
        service.updateEquipped(1L, shield.getId(), true);
        assertTrue(service.updateEquipped(1L, greatsword.getId(), true).equipped());
        assertFalse(sword.isEquipped());
        assertFalse(shield.isEquipped());
        assertThrows(InventoryConflictException.class, () -> service.updateEquipped(1L, shield.getId(), true));
        service.updateEquipped(1L, greatsword.getId(), false);
        service.updateEquipped(1L, shield.getId(), true);
        service.updateEquipped(1L, chainMail.getId(), true);
        assertThrows(InventoryConflictException.class, () -> service.updateEquipped(1L, leatherArmor.getId(), true));
    }

    @Test
    void replacesOnlyWeaponWhenEquippingOneHandedWeaponBesideShield() {
        InventoryItem sword = addItem("longsword", "Weapon", null, false, 1);
        InventoryItem shield = addItem("shield", "Armor", "Shield", false, 1);
        InventoryItem dagger = addItem("dagger", "Weapon", null, false, 1);

        service.updateEquipped(1L, sword.getId(), true);
        service.updateEquipped(1L, shield.getId(), true);
        assertTrue(service.updateEquipped(1L, dagger.getId(), true).equipped());
        assertFalse(sword.isEquipped());
        assertTrue(shield.isEquipped());
    }

    @Test
    void loadsMissingRulesForExistingEquipment() {
        InventoryItem greatsword = addItem("greatsword", "Weapon", null, null, 1);
        when(catalog.findEquipmentByIndex("greatsword")).thenReturn(
                new EquipmentDetail("greatsword", "Greatsword", "Weapon", null, true, null, null));
        ReflectionTestUtils.setField(greatsword, "equipped", true);

        assertTrue(service.updateEquipped(1L, greatsword.getId(), true).equipped());
        service.updateEquipped(1L, greatsword.getId(), false);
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
