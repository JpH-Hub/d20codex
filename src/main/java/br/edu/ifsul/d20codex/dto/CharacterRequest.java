package br.edu.ifsul.d20codex.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CharacterRequest(
        @NotBlank String name,
        @NotBlank String race,
        @NotBlank String characterClass,
        @NotNull @Min(1) @Max(20) Integer level,
        @NotNull @Min(1) @Max(20) Integer strength,
        @NotNull @Min(1) @Max(20) Integer dexterity,
        @NotNull @Min(1) @Max(20) Integer constitution,
        @NotNull @Min(1) @Max(20) Integer intelligence,
        @NotNull @Min(1) @Max(20) Integer wisdom,
        @NotNull @Min(1) @Max(20) Integer charisma) {}
