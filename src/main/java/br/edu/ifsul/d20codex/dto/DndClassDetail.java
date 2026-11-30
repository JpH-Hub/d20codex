package br.edu.ifsul.d20codex.dto;

import java.util.List;

public record DndClassDetail(String index, String name, Integer hitDie,
        List<DndCatalogEntry> savingThrows) {}
