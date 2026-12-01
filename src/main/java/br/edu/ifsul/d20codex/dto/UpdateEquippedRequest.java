package br.edu.ifsul.d20codex.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateEquippedRequest(@NotNull Boolean equipped) {}
