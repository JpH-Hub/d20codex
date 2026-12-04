package br.edu.ifsul.d20codex;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withResourceNotFound;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.client.RestClient;

import br.edu.ifsul.d20codex.controller.DndCatalogController;
import br.edu.ifsul.d20codex.dto.DndClassDetail;
import br.edu.ifsul.d20codex.dto.EquipmentDetail;
import br.edu.ifsul.d20codex.dto.RaceDetail;
import br.edu.ifsul.d20codex.dto.DndCatalogEntry;
import br.edu.ifsul.d20codex.exception.ExternalIntegrationException;
import br.edu.ifsul.d20codex.exception.GlobalExceptionHandler;
import br.edu.ifsul.d20codex.exception.InvalidDndCatalogRequestException;
import br.edu.ifsul.d20codex.exception.ResourceNotFoundException;
import br.edu.ifsul.d20codex.integration.DndApiClient;
import br.edu.ifsul.d20codex.service.DndCatalogService;

class DndCatalogTests {
    private static final String BASE_URL = "https://www.dnd5eapi.co/api/2014";

    @Test
    void mapsCatalogsAndDetailsFromExternalResponses() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE_URL);
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        DndCatalogService service = new DndCatalogService(new DndApiClient(builder.build()));
        server.expect(once(), requestTo(BASE_URL + "/races"))
                .andRespond(withSuccess("{\"count\":1,\"results\":[{\"index\":\"elf\",\"name\":\"Elf\",\"url\":\"/api/2014/races/elf\"}]}", MediaType.APPLICATION_JSON));
        server.expect(once(), requestTo(BASE_URL + "/races/elf"))
                .andRespond(withSuccess("{\"index\":\"elf\",\"name\":\"Elf\",\"size\":\"Medium\",\"speed\":30,\"languages\":[{\"index\":\"elvish\",\"name\":\"Elvish\"}]}", MediaType.APPLICATION_JSON));
        server.expect(once(), requestTo(BASE_URL + "/classes/fighter"))
                .andRespond(withSuccess("{\"index\":\"fighter\",\"name\":\"Fighter\",\"hit_die\":10,\"saving_throws\":[{\"index\":\"str\",\"name\":\"STR\"}]}", MediaType.APPLICATION_JSON));
        server.expect(once(), requestTo(BASE_URL + "/equipment/longsword"))
                .andRespond(withSuccess("{\"index\":\"longsword\",\"name\":\"Longsword\",\"equipment_category\":{\"index\":\"weapon\",\"name\":\"Weapon\"},\"properties\":[{\"index\":\"versatile\",\"name\":\"Versatile\"}],\"weight\":3,\"desc\":[\"First\",\"Second\"]}", MediaType.APPLICATION_JSON));
        server.expect(once(), requestTo(BASE_URL + "/equipment/greatsword"))
                .andRespond(withSuccess("{\"index\":\"greatsword\",\"name\":\"Greatsword\",\"equipment_category\":{\"index\":\"weapon\",\"name\":\"Weapon\"},\"properties\":[{\"index\":\"two-handed\",\"name\":\"Two-Handed\"}]}", MediaType.APPLICATION_JSON));
        server.expect(once(), requestTo(BASE_URL + "/equipment/shield"))
                .andRespond(withSuccess("{\"index\":\"shield\",\"name\":\"Shield\",\"equipment_category\":{\"index\":\"armor\",\"name\":\"Armor\"},\"armor_category\":\"Shield\"}", MediaType.APPLICATION_JSON));

        assertEquals(List.of(new DndCatalogEntry("elf", "Elf")), service.findAllRaces());
        assertEquals(new RaceDetail("elf", "Elf", "Medium", 30,
                List.of(new DndCatalogEntry("elvish", "Elvish"))), service.findRace("elf"));
        assertEquals(new DndClassDetail("fighter", "Fighter", 10,
                List.of(new DndCatalogEntry("str", "STR"))), service.findClass("fighter"));
        assertEquals(new EquipmentDetail("longsword", "Longsword", "Weapon", null, false, new BigDecimal("3"),
                List.of("First", "Second"), null, null), service.findEquipmentByIndex("longsword"));
        assertEquals(true, service.findEquipmentByIndex("greatsword").twoHanded());
        assertEquals("Shield", service.findEquipmentByIndex("shield").armorCategory());
        server.verify();
    }

    @Test
    void filtersEquipmentWithoutFetchingEveryItem() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE_URL);
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        DndCatalogService service = new DndCatalogService(new DndApiClient(builder.build()));
        String equipment = "[{\"index\":\"longsword\",\"name\":\"Longsword\"},{\"index\":\"shortsword\",\"name\":\"Shortsword\"}]";
        server.expect(once(), requestTo(BASE_URL + "/equipment"))
                .andRespond(withSuccess("{\"results\":" + equipment + "}", MediaType.APPLICATION_JSON));
        server.expect(once(), requestTo(BASE_URL + "/equipment-categories/weapon"))
                .andRespond(withSuccess("""
                        {"equipment":[
                          {"index":"longsword","name":"Longsword","url":"/api/2014/equipment/longsword"},
                          {"index":"sword-of-wounding","name":"Sword of Wounding","url":"/api/2014/magic-items/sword-of-wounding"}
                        ]}
                        """, MediaType.APPLICATION_JSON));

        assertEquals(2, service.findEquipment(null, null).size());
        assertEquals(List.of(new DndCatalogEntry("longsword", "Longsword")),
                service.findEquipment("SWORD", "weapon"));
        assertThrows(InvalidDndCatalogRequestException.class, () -> service.findEquipment(" ", null));
        assertThrows(InvalidDndCatalogRequestException.class, () -> service.findEquipment(null, "../spells"));
        assertThrows(InvalidDndCatalogRequestException.class, () -> service.findRace("../classes"));
        server.verify();
    }

    @Test
    void handlesMissingOptionalFieldsAndUpstreamFailures() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE_URL);
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        DndCatalogService service = new DndCatalogService(new DndApiClient(builder.build()));
        server.expect(once(), requestTo(BASE_URL + "/equipment/rope"))
                .andRespond(withSuccess("{\"index\":\"rope\",\"name\":\"Rope\"}", MediaType.APPLICATION_JSON));
        server.expect(once(), requestTo(BASE_URL + "/races/unknown"))
                .andRespond(withResourceNotFound());
        server.expect(once(), requestTo(BASE_URL + "/classes/fighter"))
                .andRespond(withServerError());
        server.expect(once(), requestTo(BASE_URL + "/equipment"))
                .andRespond(withException(new IOException("timeout")));

        EquipmentDetail rope = service.findEquipmentByIndex("rope");
        assertNull(rope.weight());
        assertNull(rope.description());
        assertThrows(ResourceNotFoundException.class, () -> service.findRace("unknown"));
        assertThrows(ExternalIntegrationException.class, () -> service.findClass("fighter"));
        assertThrows(ExternalIntegrationException.class, () -> service.findEquipment(null, null));
        server.verify();
    }

    @Test
    void rejectsInvalidUpstreamResponses() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE_URL);
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        DndCatalogService service = new DndCatalogService(new DndApiClient(builder.build()));
        server.expect(once(), requestTo(BASE_URL + "/races"))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));
        server.expect(once(), requestTo(BASE_URL + "/classes/fighter"))
                .andRespond(withSuccess("{\"index\":\"fighter\"}", MediaType.APPLICATION_JSON));
        server.expect(once(), requestTo(BASE_URL + "/equipment/rope"))
                .andRespond(withSuccess("{\"index\":\"rope\",\"name\":\"Rope\",\"desc\":[null]}", MediaType.APPLICATION_JSON));

        assertThrows(ExternalIntegrationException.class, service::findAllRaces);
        assertThrows(ExternalIntegrationException.class, () -> service.findClass("fighter"));
        assertThrows(ExternalIntegrationException.class, () -> service.findEquipmentByIndex("rope"));
        server.verify();
    }

    @Test
    void exposesSixRoutesAndErrorContract() throws Exception {
        DndCatalogService service = mock(DndCatalogService.class);
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new DndCatalogController(service))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
        when(service.findAllRaces()).thenReturn(List.of());
        when(service.findRace("elf")).thenReturn(new RaceDetail("elf", "Elf", "Medium", 30, List.of()));
        when(service.findAllClasses()).thenReturn(List.of(new DndCatalogEntry("fighter", "Fighter")));
        when(service.findClass("fighter")).thenReturn(new DndClassDetail("fighter", "Fighter", 10, List.of()));
        when(service.findEquipment(null, null)).thenReturn(List.of());
        when(service.findEquipmentByIndex("longsword")).thenReturn(
                new EquipmentDetail("longsword", "Longsword", "Weapon", null, false,
                        new BigDecimal("3"), List.of("First", "Second"), null, null));
        when(service.findRace("missing")).thenThrow(new ResourceNotFoundException("D&D reference not found"));
        when(service.findClass("bad")).thenThrow(new ExternalIntegrationException("D&D reference service is unavailable"));
        when(service.findEquipment(null, "invalid!")).thenThrow(new InvalidDndCatalogRequestException("Invalid reference index"));

        mvc.perform(get("/api/dnd/races")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/api/dnd/races/elf")).andExpect(status().isOk()).andExpect(jsonPath("$.speed").value(30));
        mvc.perform(get("/api/dnd/classes")).andExpect(status().isOk()).andExpect(jsonPath("$[0].index").value("fighter"));
        mvc.perform(get("/api/dnd/classes/fighter")).andExpect(status().isOk()).andExpect(jsonPath("$.hitDie").value(10));
        mvc.perform(get("/api/dnd/equipment")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/api/dnd/equipment/longsword")).andExpect(status().isOk())
                .andExpect(jsonPath("$.category").value("Weapon"))
                .andExpect(jsonPath("$.description[0]").value("First"));
        mvc.perform(get("/api/dnd/races/missing")).andExpect(status().isNotFound()).andExpect(jsonPath("$.message").exists());
        mvc.perform(get("/api/dnd/classes/bad")).andExpect(status().isBadGateway()).andExpect(jsonPath("$.message").value("D&D reference service is unavailable"));
        mvc.perform(get("/api/dnd/equipment?category=invalid!")).andExpect(status().isBadRequest());
    }
}
