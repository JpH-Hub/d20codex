package br.edu.ifsul.d20codex.dto;

import java.util.List;

public record RaceDetail(String index, String name, String size, Integer speed,
        List<DndCatalogEntry> languages) {}
