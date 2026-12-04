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

import br.edu.ifsul.d20codex.dto.EquipmentArmorClassResponse;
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
        when(characters.findById(1L)).thenReturn(Optional.of(character));
        when(characters.findByIdForUpdate(1L)).thenReturn(Optional.of(character));
        when(items.findByCharacterId(1L)).thenAnswer(invocation -> List.copyOf(inventory));
    }

    @Test
    void equipsAndUnequipsAnInventoryEntry() {
        InventoryItem sword = addItem("shortsword", "Weapon", null, false);

        assertTrue(service.updateEquipped(1L, sword.getId(), true).equipped());
        assertTrue(service.updateEquipped(1L, sword.getId(), true).equipped());
        assertFalse(service.updateEquipped(1L, sword.getId(), false).equipped());
        assertFalse(sword.isEquipped());
    }

    @Test
    void replacesTwoWeaponsAndRejectsSecondShield() {
        InventoryItem first = addItem("shortsword", "Weapon", null, false);
        InventoryItem second = addItem("dagger", "Weapon", null, false);
        InventoryItem third = addItem("longsword", "Weapon", null, false);
        InventoryItem shield = addItem("shield", "Armor", "Shield", false);
        InventoryItem otherShield = addItem("other-shield", "Armor", "Shield", false);

        service.updateEquipped(1L, first.getId(), true);
        service.updateEquipped(1L, second.getId(), true);
        assertTrue(service.updateEquipped(1L, third.getId(), true).equipped());
        assertFalse(first.isEquipped());
        assertFalse(second.isEquipped());
        service.updateEquipped(1L, third.getId(), false);
        service.updateEquipped(1L, first.getId(), true);
        service.updateEquipped(1L, shield.getId(), true);
        service.updateEquipped(1L, first.getId(), false);
        InventoryConflictException conflict = assertThrows(InventoryConflictException.class,
                () -> service.updateEquipped(1L, otherShield.getId(), true));
        assertEquals("Only one shield can be equipped", conflict.getMessage());
        assertTrue(shield.isEquipped());
        assertFalse(otherShield.isEquipped());
    }

    @Test
    void replacesWeaponAndShieldWithTwoHandedWeaponAndSwapsArmorSuits() {
        InventoryItem sword = addItem("longsword", "Weapon", null, false);
        InventoryItem greatsword = addItem("greatsword", "Weapon", null, true);
        InventoryItem shield = addItem("shield", "Armor", "Shield", false);
        InventoryItem chainMail = addItem("chain-mail", "Armor", "Heavy", false);
        InventoryItem leatherArmor = addItem("leather-armor", "Armor", "Light", false);

        service.updateEquipped(1L, sword.getId(), true);
        service.updateEquipped(1L, shield.getId(), true);
        assertTrue(service.updateEquipped(1L, greatsword.getId(), true).equipped());
        assertFalse(sword.isEquipped());
        assertFalse(shield.isEquipped());
        InventoryConflictException conflict = assertThrows(InventoryConflictException.class,
                () -> service.updateEquipped(1L, shield.getId(), true));
        assertEquals("Not enough free hands to equip shield", conflict.getMessage());
        service.updateEquipped(1L, greatsword.getId(), false);
        service.updateEquipped(1L, shield.getId(), true);
        service.updateEquipped(1L, chainMail.getId(), true);
        assertTrue(service.updateEquipped(1L, leatherArmor.getId(), true).equipped());
        assertFalse(chainMail.isEquipped());
        assertTrue(shield.isEquipped());
    }

    @Test
    void replacesOnlyWeaponWhenEquippingOneHandedWeaponBesideShield() {
        InventoryItem sword = addItem("longsword", "Weapon", null, false);
        InventoryItem shield = addItem("shield", "Armor", "Shield", false);
        InventoryItem dagger = addItem("dagger", "Weapon", null, false);

        service.updateEquipped(1L, sword.getId(), true);
        service.updateEquipped(1L, shield.getId(), true);
        assertTrue(service.updateEquipped(1L, dagger.getId(), true).equipped());
        assertFalse(sword.isEquipped());
        assertTrue(shield.isEquipped());
    }

    @Test
    void loadsMissingRulesForExistingEquipment() {
        InventoryItem greatsword = addItem("greatsword", "Weapon", null, null);
        when(catalog.findEquipmentByIndex("greatsword")).thenReturn(
                new EquipmentDetail("greatsword", "Greatsword", "Weapon", null, true, null, null, null, null));
        ReflectionTestUtils.setField(greatsword, "equipped", true);

        assertTrue(service.updateEquipped(1L, greatsword.getId(), true).equipped());
        service.updateEquipped(1L, greatsword.getId(), false);
        verify(catalog).findEquipmentByIndex("greatsword");
    }

    @Test
    void calculatesDefenseFromEquipmentAndShowsItsSources() {
        ReflectionTestUtils.setField(character, "dexterity", 18);
        InventoryItem chainMail = addItem("chain-mail", "Armor", "Heavy", null);
        InventoryItem shield = addItem("shield", "Armor", "Shield", null);
        stubArmor(chainMail, 16, false, null);
        stubArmor(shield, 2, false, null);

        assertEquals(14, service.findEquipmentArmorClass(1L).total());
        chainMail.setEquipped(true);
        shield.setEquipped(true);
        assertEquals(new EquipmentArmorClassResponse(18, 16, "chain-mail", 0, 2, "shield"),
                service.findEquipmentArmorClass(1L));
        shield.setEquipped(false);
        assertEquals(16, service.findEquipmentArmorClass(1L).total());
    }

    @Test
    void appliesFullDexterityToLightArmorAndCapsOnlyPositiveDexterityForMediumArmor() {
        InventoryItem leather = addItem("leather-armor", "Armor", "Light", null);
        InventoryItem breastplate = addItem("breastplate", "Armor", "Medium", null);
        stubArmor(leather, 11, true, null);
        stubArmor(breastplate, 14, true, 2);

        ReflectionTestUtils.setField(character, "dexterity", 18);
        leather.setEquipped(true);
        assertEquals(15, service.findEquipmentArmorClass(1L).total());
        leather.setEquipped(false);
        breastplate.setEquipped(true);
        assertEquals(16, service.findEquipmentArmorClass(1L).total());
        ReflectionTestUtils.setField(character, "dexterity", 9);
        assertEquals(13, service.findEquipmentArmorClass(1L).total());
    }

    private void stubArmor(InventoryItem item, int base, boolean dexterityBonus, Integer maxBonus) {
        Equipment equipment = item.getEquipment();
        when(catalog.findEquipmentByIndex(equipment.getExternalId())).thenReturn(new EquipmentDetail(
                equipment.getExternalId(), equipment.getName(), "Armor", equipment.getArmorCategory(), false,
                null, null, new EquipmentDetail.ArmorClass(base, dexterityBonus, maxBonus), null));
    }

    private InventoryItem addItem(String index, String category, String armorCategory, Boolean twoHanded) {
        Equipment equipment = new Equipment(index, index, category, armorCategory, twoHanded);
        ReflectionTestUtils.setField(equipment, "id", (long) inventory.size() + 1);
        InventoryItem item = new InventoryItem(character, equipment);
        ReflectionTestUtils.setField(item, "id", (long) inventory.size() + 1);
        inventory.add(item);
        when(items.findByIdAndCharacterId(item.getId(), 1L)).thenReturn(Optional.of(item));
        return item;
    }
}
