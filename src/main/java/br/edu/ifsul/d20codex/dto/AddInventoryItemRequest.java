package br.edu.ifsul.d20codex.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record AddInventoryItemRequest(@NotBlank @Pattern(regexp = "[a-z0-9]+(?:-[a-z0-9]+)*") String externalId) {}
