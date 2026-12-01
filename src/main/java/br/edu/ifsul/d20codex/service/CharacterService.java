package br.edu.ifsul.d20codex.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifsul.d20codex.dto.CharacterRequest;
import br.edu.ifsul.d20codex.dto.CharacterResponse;
import br.edu.ifsul.d20codex.exception.ResourceNotFoundException;
import br.edu.ifsul.d20codex.model.Character;
import br.edu.ifsul.d20codex.repository.CharacterRepository;
import br.edu.ifsul.d20codex.repository.InventoryItemRepository;

@Service
public class CharacterService {
    private final CharacterRepository repository;
    private final InventoryItemRepository inventoryItemRepository;

    public CharacterService(CharacterRepository repository, InventoryItemRepository inventoryItemRepository) {
        this.repository = repository;
        this.inventoryItemRepository = inventoryItemRepository;
    }

    @Transactional
    public CharacterResponse createCharacter(CharacterRequest request) {
        Character character = new Character(request.name(), request.race(), request.characterClass(),
                request.level(), request.strength(), request.dexterity(), request.constitution(),
                request.intelligence(), request.wisdom(), request.charisma());
        return toResponse(repository.save(character));
    }

    @Transactional(readOnly = true)
    public List<CharacterResponse> findAllCharacters() {
        List<CharacterResponse> responses = new ArrayList<>();
        for (Character character : repository.findAll()) {
            responses.add(toResponse(character));
        }
        return responses;
    }

    @Transactional(readOnly = true)
    public CharacterResponse findCharacterById(Long id) {
        return toResponse(findCharacter(id));
    }

    @Transactional
    public CharacterResponse updateCharacter(Long id, CharacterRequest request) {
        Character character = findCharacter(id);
        character.update(request.name(), request.race(), request.characterClass(), request.level(),
                request.strength(), request.dexterity(), request.constitution(), request.intelligence(),
                request.wisdom(), request.charisma());
        return toResponse(character);
    }

    @Transactional
    public void deleteCharacter(Long id) {
        Character character = findCharacter(id);
        inventoryItemRepository.deleteByCharacterId(id);
        repository.delete(character);
    }

    private Character findCharacter(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Character not found: " + id));
    }

    private CharacterResponse toResponse(Character character) {
        return new CharacterResponse(character.getId(), character.getName(), character.getRace(),
                character.getCharacterClass(), character.getLevel(), character.getStrength(),
                character.getDexterity(), character.getConstitution(), character.getIntelligence(),
                character.getWisdom(), character.getCharisma(), character.getCreatedAt());
    }
}
