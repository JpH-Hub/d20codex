package br.edu.ifsul.d20codex.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifsul.d20codex.dto.CharacterExportResponse;
import br.edu.ifsul.d20codex.dto.CharacterResponse;

@Service
public class CharacterExportService {
    private final CharacterService characterService;
    private final InventoryService inventoryService;

    public CharacterExportService(CharacterService characterService, InventoryService inventoryService) {
        this.characterService = characterService;
        this.inventoryService = inventoryService;
    }

    @Transactional(readOnly = true)
    public CharacterExportResponse exportCharacter(Long id) {
        CharacterResponse character = characterService.findCharacterById(id);
        return new CharacterExportResponse(character.id(), character.name(), character.race(),
                character.characterClass(), character.level(), character.strength(), character.dexterity(),
                character.constitution(), character.intelligence(), character.wisdom(), character.charisma(),
                character.createdAt(), inventoryService.findInventory(id));
    }
}
