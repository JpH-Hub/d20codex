package br.edu.ifsul.d20codex;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import br.edu.ifsul.d20codex.controller.CharacterController;
import br.edu.ifsul.d20codex.dto.CharacterResponse;
import br.edu.ifsul.d20codex.dto.EquipmentResponse;
import br.edu.ifsul.d20codex.dto.InventoryItemResponse;
import br.edu.ifsul.d20codex.exception.GlobalExceptionHandler;
import br.edu.ifsul.d20codex.exception.ResourceNotFoundException;
import br.edu.ifsul.d20codex.service.CharacterExportService;
import br.edu.ifsul.d20codex.service.CharacterService;
import br.edu.ifsul.d20codex.service.InventoryService;

class CharacterExportTests {
    private CharacterService characterService;
    private InventoryService inventoryService;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        characterService = mock(CharacterService.class);
        inventoryService = mock(InventoryService.class);
        CharacterExportService exportService = new CharacterExportService(characterService, inventoryService);
        mvc = MockMvcBuilders.standaloneSetup(new CharacterController(characterService, exportService))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    @Test
    void downloadsCurrentCharacterAndInventoryAsJson() throws Exception {
        when(characterService.findCharacterById(7L)).thenReturn(character());
        when(inventoryService.findInventory(7L)).thenReturn(List.of(new InventoryItemResponse(8L,
                new EquipmentResponse(9L, "longsword", "Longsword", null), true)));

        mvc.perform(get("/api/characters/7/export"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"character-7.json\""))
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.name").value("Aria"))
                .andExpect(jsonPath("$.race").value("Elf"))
                .andExpect(jsonPath("$.characterClass").value("Wizard"))
                .andExpect(jsonPath("$.level").value(2))
                .andExpect(jsonPath("$.strength").value(10))
                .andExpect(jsonPath("$.dexterity").value(11))
                .andExpect(jsonPath("$.constitution").value(12))
                .andExpect(jsonPath("$.intelligence").value(20))
                .andExpect(jsonPath("$.wisdom").value(13))
                .andExpect(jsonPath("$.charisma").value(14))
                .andExpect(jsonPath("$.createdAt").value("2026-12-01T12:00:00Z"))
                .andExpect(jsonPath("$.inventory[0].id").value(8))
                .andExpect(jsonPath("$.inventory[0].equipment.id").value(9))
                .andExpect(jsonPath("$.inventory[0].equipment.externalId").value("longsword"))
                .andExpect(jsonPath("$.inventory[0].equipment.name").value("Longsword"))
                .andExpect(jsonPath("$.inventory[0].equipment.category").value(nullValue()))
                .andExpect(jsonPath("$.inventory[0].quantity").doesNotExist())
                .andExpect(jsonPath("$.inventory[0].equippedQuantity").doesNotExist())
                .andExpect(jsonPath("$.inventory[0].equipped").value(true));
        verify(inventoryService).findInventory(7L);
    }

    @Test
    void downloadsAnEmptyInventory() throws Exception {
        when(characterService.findCharacterById(7L)).thenReturn(character());
        when(inventoryService.findInventory(7L)).thenReturn(List.of());

        mvc.perform(get("/api/characters/7/export"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.inventory.length()").value(0));
    }

    @Test
    void rejectsMissingAndMalformedCharacterIdsWithoutDownloadHeaders() throws Exception {
        when(characterService.findCharacterById(9L)).thenThrow(new ResourceNotFoundException("Character not found: 9"));

        mvc.perform(get("/api/characters/9/export"))
                .andExpect(status().isNotFound())
                .andExpect(header().doesNotExist(HttpHeaders.CONTENT_DISPOSITION))
                .andExpect(jsonPath("$.message").value("Character not found: 9"));
        mvc.perform(get("/api/characters/nope/export"))
                .andExpect(status().isBadRequest())
                .andExpect(header().doesNotExist(HttpHeaders.CONTENT_DISPOSITION));
        verifyNoInteractions(inventoryService);
    }

    private CharacterResponse character() {
        return new CharacterResponse(7L, "Aria", "Elf", "Wizard", 2, 10, 11, 12, 20, 13, 14,
                Instant.parse("2026-12-01T12:00:00Z"));
    }
}
