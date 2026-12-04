package br.edu.ifsul.d20codex.dto;

import java.math.BigDecimal;
import java.util.List;

public record EquipmentDetail(String index, String name, String category, String armorCategory, boolean twoHanded,
        BigDecimal weight, List<String> description, ArmorClass armorClass, Damage damage) {

    public record ArmorClass(Integer base, boolean dexterityBonus, Integer maxBonus) {}
    public record Damage(String dice, String type) {}
}
