package br.edu.ifsul.d20codex;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import br.edu.ifsul.d20codex.controller.InventoryController;
import br.edu.ifsul.d20codex.dto.AddInventoryItemRequest;
import br.edu.ifsul.d20codex.dto.EquipmentDetail;
import br.edu.ifsul.d20codex.dto.EquipmentResponse;
import br.edu.ifsul.d20codex.dto.InventoryItemResponse;
import br.edu.ifsul.d20codex.exception.GlobalExceptionHandler;
import br.edu.ifsul.d20codex.exception.InvalidInventoryRequestException;
import br.edu.ifsul.d20codex.exception.InventoryConflictException;
import br.edu.ifsul.d20codex.exception.ResourceNotFoundException;
import br.edu.ifsul.d20codex.model.Character;
import br.edu.ifsul.d20codex.model.Equipment;
import br.edu.ifsul.d20codex.model.InventoryItem;
import br.edu.ifsul.d20codex.repository.CharacterRepository;
import br.edu.ifsul.d20codex.repository.EquipmentRepository;
import br.edu.ifsul.d20codex.repository.InventoryItemRepository;
import br.edu.ifsul.d20codex.service.DndCatalogService;
import br.edu.ifsul.d20codex.service.InventoryService;

class InventoryTests {
    @Test
    void addsAndIncrementsAnExistingEquipmentForOneCharacter() {
        CharacterRepository characters = mock(CharacterRepository.class);
        EquipmentRepository equipmentRepository = mock(EquipmentRepository.class);
        InventoryItemRepository items = mock(InventoryItemRepository.class);
        InventoryService service = new InventoryService(characters, equipmentRepository, items, mock(DndCatalogService.class));
        Character character = new Character("Aria", "Elf", "Wizard", 1, 10, 10, 10, 10, 10, 10);
        Equipment equipment = new Equipment("longsword", "Longsword", "Weapon", null, false);
        ReflectionTestUtils.setField(equipment, "id", 4L);
        when(characters.findByIdForUpdate(1L)).thenReturn(Optional.of(character));
        when(equipmentRepository.findByExternalId("longsword")).thenReturn(Optional.of(equipment));
        InventoryItem item = new InventoryItem(character, equipment, 2);
        ReflectionTestUtils.setField(item, "id", 7L);
        when(items.findByCharacterIdAndEquipmentId(1L, 4L)).thenReturn(Optional.empty(), Optional.of(item));
        when(items.save(any())).thenReturn(item);

        InventoryService.AdditionResult first = service.addInventoryItem(1L, new AddInventoryItemRequest("longsword", 2));
        assertTrue(first.created());
        assertFalse(first.item().equipped());
        InventoryService.AdditionResult second = service.addInventoryItem(1L, new AddInventoryItemRequest("longsword", 3));
        assertFalse(second.created());
        assertEquals(5, second.item().quantity());
        verify(characters, org.mockito.Mockito.times(2)).findByIdForUpdate(1L);
    }

    @Test
    void fetchesUnknownEquipmentOnceAndKeepsSharedEquipment() {
        CharacterRepository characters = mock(CharacterRepository.class);
        EquipmentRepository equipmentRepository = mock(EquipmentRepository.class);
        InventoryItemRepository items = mock(InventoryItemRepository.class);
        DndCatalogService catalog = mock(DndCatalogService.class);
        InventoryService service = new InventoryService(characters, equipmentRepository, items, catalog);
        Character character = new Character("Aria", "Elf", "Wizard", 1, 10, 10, 10, 10, 10, 10);
        when(characters.findByIdForUpdate(1L)).thenReturn(Optional.of(character));
        when(catalog.findEquipmentByIndex("rope")).thenReturn(new EquipmentDetail(
                "rope", "Rope", "Adventuring Gear", null, false, null, null));
        when(equipmentRepository.saveAndFlush(any())).thenAnswer(invocation -> {
            Equipment equipment = invocation.getArgument(0);
            ReflectionTestUtils.setField(equipment, "id", 5L);
            return equipment;
        });
        when(items.save(any())).thenAnswer(invocation -> {
            InventoryItem item = invocation.getArgument(0);
            ReflectionTestUtils.setField(item, "id", 8L);
            return item;
        });

        InventoryService.AdditionResult result = service.addInventoryItem(1L, new AddInventoryItemRequest("rope", 1));
        assertEquals("rope", result.item().equipment().externalId());
        assertEquals("Adventuring Gear", result.item().equipment().category());
        verify(catalog).findEquipmentByIndex("rope");
        verify(equipmentRepository).saveAndFlush(any());
        verify(items).save(any());
    }

    @Test
    void updatesAndRemovesOnlyItemsOwnedByCharacter() {
        CharacterRepository characters = mock(CharacterRepository.class);
        InventoryItemRepository items = mock(InventoryItemRepository.class);
        InventoryService service = new InventoryService(characters, mock(EquipmentRepository.class), items, mock(DndCatalogService.class));
        Character character = new Character("Aria", "Elf", "Wizard", 1, 10, 10, 10, 10, 10, 10);
        Equipment equipment = new Equipment("rope", "Rope", null, null, false);
        InventoryItem item = new InventoryItem(character, equipment, 1);
        ReflectionTestUtils.setField(item, "id", 7L);
        when(characters.findById(1L)).thenReturn(Optional.of(character));
        when(characters.findByIdForUpdate(1L)).thenReturn(Optional.of(character));
        when(items.findByCharacterId(1L)).thenReturn(List.of(item));
        when(items.findByIdAndCharacterId(7L, 1L)).thenReturn(Optional.of(item));

        assertEquals(1, service.findInventory(1L).size());
        assertEquals(4, service.updateQuantity(1L, 7L, 4).quantity());
        assertTrue(service.updateEquipped(1L, 7L, true).equipped());
        service.deleteInventoryItem(1L, 7L);
        verify(items).delete(item);
        assertThrows(ResourceNotFoundException.class, () -> service.updateQuantity(2L, 7L, 4));
        assertThrows(ResourceNotFoundException.class, () -> service.findInventory(2L));
    }

    @Test
    void rejectsOverflowAndInvalidHttpRequests() throws Exception {
        CharacterRepository characters = mock(CharacterRepository.class);
        EquipmentRepository equipmentRepository = mock(EquipmentRepository.class);
        InventoryItemRepository items = mock(InventoryItemRepository.class);
        InventoryService service = new InventoryService(characters, equipmentRepository, items, mock(DndCatalogService.class));
        Character character = new Character("Aria", "Elf", "Wizard", 1, 10, 10, 10, 10, 10, 10);
        Equipment equipment = new Equipment("rope", "Rope", null, null, false);
        ReflectionTestUtils.setField(equipment, "id", 5L);
        InventoryItem item = new InventoryItem(character, equipment, Integer.MAX_VALUE);
        when(characters.findByIdForUpdate(1L)).thenReturn(Optional.of(character));
        when(equipmentRepository.findByExternalId("rope")).thenReturn(Optional.of(equipment));
        when(items.findByCharacterIdAndEquipmentId(1L, 5L)).thenReturn(Optional.of(item));
        assertThrows(InvalidInventoryRequestException.class,
                () -> service.addInventoryItem(1L, new AddInventoryItemRequest("rope", 1)));

        InventoryService controllerService = mock(InventoryService.class);
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new InventoryController(controllerService))
                .setControllerAdvice(new GlobalExceptionHandler()).setValidator(validator).build();
        String base = "/api/characters/1/inventory-items";
        mvc.perform(post(base).contentType(MediaType.APPLICATION_JSON).content("{\"externalId\":\"../rope\",\"quantity\":0}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors.externalId").exists());
        mvc.perform(put(base + "/7/quantity").contentType(MediaType.APPLICATION_JSON).content("{\"quantity\":0}"))
                .andExpect(status().isBadRequest());
        mvc.perform(put(base + "/7/equipped").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        mvc.perform(put(base + "/7/equipped-quantity").contentType(MediaType.APPLICATION_JSON)
                .content("{\"equippedQuantity\":-1}")).andExpect(status().isBadRequest());
        when(controllerService.findInventory(1L)).thenReturn(List.of());
        mvc.perform(get(base)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        when(controllerService.addInventoryItem(any(), any())).thenReturn(new InventoryService.AdditionResult(
                new InventoryItemResponse(8L, new EquipmentResponse(5L, "rope", "Rope", null), 1, 0, false), true));
        mvc.perform(post(base).contentType(MediaType.APPLICATION_JSON).content("{\"externalId\":\"rope\",\"quantity\":1}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.equipment.externalId").value("rope"));
        when(controllerService.addInventoryItem(any(), any())).thenReturn(new InventoryService.AdditionResult(
                new InventoryItemResponse(8L, new EquipmentResponse(5L, "rope", "Rope", null), 2, 0, false), false));
        mvc.perform(post(base).contentType(MediaType.APPLICATION_JSON).content("{\"externalId\":\"rope\",\"quantity\":1}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.quantity").value(2));
        when(controllerService.updateEquippedQuantity(1L, 7L, 2)).thenReturn(new InventoryItemResponse(7L,
                new EquipmentResponse(5L, "rope", "Rope", null), 2, 2, true));
        mvc.perform(put(base + "/7/equipped-quantity").contentType(MediaType.APPLICATION_JSON)
                .content("{\"equippedQuantity\":2}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.equippedQuantity").value(2));
        when(controllerService.updateEquippedQuantity(1L, 8L, 2))
                .thenThrow(new InventoryConflictException("Equipment exceeds available hands"));
        mvc.perform(put(base + "/8/equipped-quantity").contentType(MediaType.APPLICATION_JSON)
                .content("{\"equippedQuantity\":2}"))
                .andExpect(status().isConflict());
        when(controllerService.findInventory(9L)).thenThrow(new ResourceNotFoundException("Character not found: 9"));
        mvc.perform(get("/api/characters/9/inventory-items")).andExpect(status().isNotFound());
        when(controllerService.addInventoryItem(org.mockito.Mockito.eq(10L), any()))
                .thenThrow(new DataIntegrityViolationException("duplicate"));
        mvc.perform(post("/api/characters/10/inventory-items").contentType(MediaType.APPLICATION_JSON)
                .content("{\"externalId\":\"rope\",\"quantity\":1}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Data conflict; retry the request"));
        mvc.perform(delete(base + "/7")).andExpect(status().isNoContent());
    }
}
