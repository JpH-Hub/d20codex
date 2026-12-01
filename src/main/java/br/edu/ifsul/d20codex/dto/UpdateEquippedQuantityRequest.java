package br.edu.ifsul.d20codex.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record UpdateEquippedQuantityRequest(@NotNull @Min(0) Integer equippedQuantity) {}
