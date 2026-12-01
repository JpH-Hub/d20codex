package br.edu.ifsul.d20codex;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import br.edu.ifsul.d20codex.controller.CharacterController;
import br.edu.ifsul.d20codex.dto.CharacterRequest;
import br.edu.ifsul.d20codex.dto.CharacterResponse;
import br.edu.ifsul.d20codex.exception.GlobalExceptionHandler;
import br.edu.ifsul.d20codex.exception.ResourceNotFoundException;
import br.edu.ifsul.d20codex.model.Character;
import br.edu.ifsul.d20codex.repository.CharacterRepository;
import br.edu.ifsul.d20codex.repository.InventoryItemRepository;
import br.edu.ifsul.d20codex.service.CharacterService;
import br.edu.ifsul.d20codex.service.CharacterExportService;

class CharacterTests {
    private static final String VALID_JSON = """
            {"name":"Aria","race":"Elf","characterClass":"Wizard","level":1,
            "strength":10,"dexterity":11,"constitution":12,"intelligence":20,"wisdom":13,"charisma":14}
            """;
    private CharacterService service;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        service = mock(CharacterService.class);
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mvc = MockMvcBuilders.standaloneSetup(new CharacterController(service, mock(CharacterExportService.class)))
                .setControllerAdvice(new GlobalExceptionHandler()).setValidator(validator).build();
    }

    @Test
    void handlesCrudRoutes() throws Exception {
        CharacterResponse response = response();
        when(service.createCharacter(any())).thenReturn(response);
        when(service.findAllCharacters()).thenReturn(List.of(), List.of(response));
        when(service.findCharacterById(1L)).thenReturn(response);
        when(service.updateCharacter(any(), any())).thenReturn(response);

        mvc.perform(post("/api/characters").contentType(MediaType.APPLICATION_JSON).content(VALID_JSON))
                .andExpect(status().isCreated()).andExpect(header().string("Location", "http://localhost/api/characters/1"))
                .andExpect(jsonPath("$.id").value(1));
        mvc.perform(get("/api/characters")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/api/characters")).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/characters/1")).andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Aria"));
        mvc.perform(put("/api/characters/1").contentType(MediaType.APPLICATION_JSON).content(VALID_JSON))
                .andExpect(status().isOk());
        mvc.perform(delete("/api/characters/1")).andExpect(status().isNoContent());
        verify(service).deleteCharacter(1L);
    }

    @Test
    void rejectsInvalidInputAndMissingCharacters() throws Exception {
        String invalid = VALID_JSON.replace("\"Aria\"", "\"  \"").replace("\"level\":1", "\"level\":0")
                .replace("\"intelligence\":20", "\"intelligence\":21");
        mvc.perform(post("/api/characters").contentType(MediaType.APPLICATION_JSON).content(invalid))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors.name").exists())
                .andExpect(jsonPath("$.fieldErrors.level").exists())
                .andExpect(jsonPath("$.fieldErrors.intelligence").exists());
        mvc.perform(put("/api/characters/1").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/characters/nope")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors").doesNotExist());

        when(service.findCharacterById(9L)).thenThrow(new ResourceNotFoundException("Character not found: 9"));
        when(service.updateCharacter(any(), any())).thenThrow(new ResourceNotFoundException("Character not found: 9"));
        doThrow(new ResourceNotFoundException("Character not found: 9")).when(service).deleteCharacter(9L);
        mvc.perform(get("/api/characters/9")).andExpect(status().isNotFound());
        mvc.perform(put("/api/characters/9").contentType(MediaType.APPLICATION_JSON).content(VALID_JSON))
                .andExpect(status().isNotFound());
        mvc.perform(delete("/api/characters/9")).andExpect(status().isNotFound());
    }

    @Test
    void rejectsTextLongerThanDatabaseColumnsBeforeSaving() throws Exception {
        String longText = "x".repeat(256);
        String invalid = VALID_JSON.replace("Aria", longText).replace("Elf", longText)
                .replace("Wizard", longText);

        mvc.perform(post("/api/characters").contentType(MediaType.APPLICATION_JSON).content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").value("must have at most 255 characters"))
                .andExpect(jsonPath("$.fieldErrors.race").exists())
                .andExpect(jsonPath("$.fieldErrors.characterClass").exists());
        mvc.perform(put("/api/characters/1").contentType(MediaType.APPLICATION_JSON).content(invalid))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void preservesIdentityAndCreationTimeOnUpdate() {
        CharacterRepository repository = mock(CharacterRepository.class);
        Character character = new Character("Old", "Human", "Fighter", 1, 1, 1, 1, 1, 1, 1);
        ReflectionTestUtils.setField(character, "id", 7L);
        Instant createdAt = character.getCreatedAt();
        when(repository.findById(7L)).thenReturn(Optional.of(character));
        CharacterService actualService = new CharacterService(repository, mock(InventoryItemRepository.class));
        CharacterRequest request = new CharacterRequest("Aria", "Elf", "Wizard", 20, 20, 20, 20, 20, 20, 20);

        CharacterResponse updated = actualService.updateCharacter(7L, request);
        assertEquals(7L, updated.id());
        assertEquals(createdAt, updated.createdAt());
        assertEquals("Aria", updated.name());
        assertEquals(20, updated.level());
        assertThrows(ResourceNotFoundException.class, () -> actualService.findCharacterById(8L));
    }

    @Test
    void createsListsAndDeletesThroughRepository() {
        CharacterRepository repository = mock(CharacterRepository.class);
        InventoryItemRepository inventoryItemRepository = mock(InventoryItemRepository.class);
        CharacterService actualService = new CharacterService(repository, inventoryItemRepository);
        CharacterRequest request = new CharacterRequest("Aria", "Elf", "Wizard", 1, 1, 1, 1, 1, 1, 1);
        when(repository.save(any())).thenAnswer(invocation -> {
            Character character = invocation.getArgument(0);
            ReflectionTestUtils.setField(character, "id", 7L);
            return character;
        });

        CharacterResponse created = actualService.createCharacter(request);
        assertEquals(7L, created.id());
        assertEquals(1, created.level());
        when(repository.findAll()).thenReturn(List.of());
        assertEquals(List.of(), actualService.findAllCharacters());
        when(repository.findById(7L)).thenReturn(Optional.of(new Character("Aria", "Elf", "Wizard", 1, 1, 1, 1, 1, 1, 1)));
        actualService.deleteCharacter(7L);
        verify(inventoryItemRepository).deleteByCharacterId(7L);
        verify(repository).delete(any(Character.class));
        assertThrows(ResourceNotFoundException.class, () -> actualService.deleteCharacter(8L));
    }

    private CharacterResponse response() {
        return new CharacterResponse(1L, "Aria", "Elf", "Wizard", 1, 10, 11, 12, 20, 13, 14, Instant.now());
    }
}
