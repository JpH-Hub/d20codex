package br.edu.ifsul.d20codex.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import br.edu.ifsul.d20codex.dto.DndClassDetail;
import br.edu.ifsul.d20codex.dto.EquipmentDetail;
import br.edu.ifsul.d20codex.dto.RaceDetail;
import br.edu.ifsul.d20codex.dto.DndCatalogEntry;
import br.edu.ifsul.d20codex.exception.InvalidDndCatalogRequestException;
import br.edu.ifsul.d20codex.integration.DndApiClient;

@Service
public class DndCatalogService {
    private static final Pattern INDEX_PATTERN = Pattern.compile("[a-z0-9]+(?:-[a-z0-9]+)*");
    private final DndApiClient dndApiClient;

    public DndCatalogService(DndApiClient dndApiClient) {
        this.dndApiClient = dndApiClient;
    }

    public List<DndCatalogEntry> findAllRaces() {
        return dndApiClient.findRaces();
    }

    public RaceDetail findRace(String index) {
        validateIndex(index);
        DndApiClient.RaceResource race = dndApiClient.findRace(index);
        return new RaceDetail(race.index(), race.name(), race.size(), race.speed(), race.languages());
    }

    public List<DndCatalogEntry> findAllClasses() {
        return dndApiClient.findClasses();
    }

    public DndClassDetail findClass(String index) {
        validateIndex(index);
        DndApiClient.ClassResource characterClass = dndApiClient.findClass(index);
        return new DndClassDetail(characterClass.index(), characterClass.name(), characterClass.hitDie(),
                characterClass.savingThrows());
    }

    public List<DndCatalogEntry> findEquipment(String name, String category) {
        if (name != null && name.isBlank()) {
            throw new InvalidDndCatalogRequestException("Name must not be blank");
        }
        List<DndCatalogEntry> equipment;
        if (category == null) {
            equipment = dndApiClient.findEquipmentCatalog();
        } else {
            validateIndex(category);
            equipment = dndApiClient.findEquipmentByCategory(category);
        }
        if (name == null) {
            return equipment;
        }
        String normalizedName = name.strip().toLowerCase(Locale.ROOT);
        List<DndCatalogEntry> matchingEquipment = new ArrayList<>();
        for (DndCatalogEntry equipmentEntry : equipment) {
            if (equipmentEntry.name().toLowerCase(Locale.ROOT).contains(normalizedName)) {
                matchingEquipment.add(equipmentEntry);
            }
        }
        return matchingEquipment;
    }

    public EquipmentDetail findEquipmentByIndex(String index) {
        validateIndex(index);
        DndApiClient.EquipmentResource equipment = dndApiClient.findEquipment(index);
        String category = equipment.equipmentCategory() == null ? null : equipment.equipmentCategory().name();
        boolean twoHanded = false;
        if (equipment.properties() != null) {
            for (DndCatalogEntry property : equipment.properties()) {
                if (property != null && "two-handed".equals(property.index())) {
                    twoHanded = true;
                }
            }
        }
        return new EquipmentDetail(equipment.index(), equipment.name(), category,
                equipment.armorCategory(), twoHanded, equipment.weight(), equipment.desc(),
                toArmorClass(equipment.armorClass()), toDamage(equipment.damage()));
    }

    private EquipmentDetail.ArmorClass toArmorClass(DndApiClient.ArmorClassResource armorClass) {
        return armorClass == null || armorClass.base() == null ? null
                : new EquipmentDetail.ArmorClass(armorClass.base(), armorClass.dexterityBonus(), armorClass.maxBonus());
    }

    private EquipmentDetail.Damage toDamage(DndApiClient.DamageResource damage) {
        return damage == null || damage.dice() == null ? null
                : new EquipmentDetail.Damage(damage.dice(), damage.type() == null ? null : damage.type().name());
    }

    private void validateIndex(String index) {
        if (index == null || !INDEX_PATTERN.matcher(index).matches()) {
            throw new InvalidDndCatalogRequestException("Invalid reference index");
        }
    }
}
