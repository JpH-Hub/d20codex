package br.edu.ifsul.d20codex.dto;

import java.time.Instant;

public record CharacterResponse(Long id, String name, String race, String characterClass, int level,
                                int strength, int dexterity, int constitution, int intelligence,
                                int wisdom, int charisma, Instant createdAt) {}
