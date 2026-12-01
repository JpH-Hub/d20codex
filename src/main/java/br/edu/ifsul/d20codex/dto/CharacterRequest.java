package br.edu.ifsul.d20codex.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CharacterRequest(
        @NotBlank @Size(max = 255, message = "must have at most 255 characters") String name,
        @NotBlank @Size(max = 255, message = "must have at most 255 characters") String race,
        @NotBlank @Size(max = 255, message = "must have at most 255 characters") String characterClass,
        @NotNull @Min(1) @Max(20) Integer level,
        @NotNull @Min(1) @Max(20) Integer strength,
        @NotNull @Min(1) @Max(20) Integer dexterity,
        @NotNull @Min(1) @Max(20) Integer constitution,
        @NotNull @Min(1) @Max(20) Integer intelligence,
        @NotNull @Min(1) @Max(20) Integer wisdom,
        @NotNull @Min(1) @Max(20) Integer charisma) {}
