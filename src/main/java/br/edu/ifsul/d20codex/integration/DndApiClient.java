package br.edu.ifsul.d20codex.integration;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import com.fasterxml.jackson.annotation.JsonProperty;

import br.edu.ifsul.d20codex.dto.DndCatalogEntry;
import br.edu.ifsul.d20codex.exception.ExternalIntegrationException;
import br.edu.ifsul.d20codex.exception.ResourceNotFoundException;

@Component
public class DndApiClient {
    private static final Logger logger = LoggerFactory.getLogger(DndApiClient.class);
    private final RestClient restClient;

    public DndApiClient(RestClient dndRestClient) {
        this.restClient = dndRestClient;
    }

    public List<DndCatalogEntry> findRaces() {
        CatalogResponse response = get("/races", CatalogResponse.class);
        validateReferences(response.results(), "races");
        return response.results();
    }

    public List<DndCatalogEntry> findClasses() {
        CatalogResponse response = get("/classes", CatalogResponse.class);
        validateReferences(response.results(), "classes");
        return response.results();
    }

    public List<DndCatalogEntry> findEquipmentCatalog() {
        CatalogResponse response = get("/equipment", CatalogResponse.class);
        validateReferences(response.results(), "equipment");
        return response.results();
    }

    public RaceResource findRace(String index) {
        RaceResource race = get("/races/" + index, RaceResource.class);
        if (race.index() == null || race.name() == null) {
            throw invalidResponse("races/" + index);
        }
        return race;
    }

    public ClassResource findClass(String index) {
        ClassResource characterClass = get("/classes/" + index, ClassResource.class);
        if (characterClass.index() == null || characterClass.name() == null) {
            throw invalidResponse("classes/" + index);
        }
        return characterClass;
    }

    public EquipmentResource findEquipment(String index) {
        EquipmentResource equipment = get("/equipment/" + index, EquipmentResource.class);
        if (equipment.index() == null || equipment.name() == null
                || equipment.desc() != null && equipment.desc().contains(null)) {
            throw invalidResponse("equipment/" + index);
        }
        return equipment;
    }

    public List<DndCatalogEntry> findEquipmentByCategory(String index) {
        String path = "/equipment-categories/" + index;
        CategoryResource response = get(path, CategoryResource.class);
        if (response.equipment() == null) {
            throw invalidResponse(path);
        }
        List<DndCatalogEntry> equipment = new ArrayList<>();
        for (EquipmentReference reference : response.equipment()) {
            if (reference == null || reference.index() == null || reference.name() == null
                    || reference.url() == null) {
                throw invalidResponse(path);
            }
            if (reference.url().equals("/api/2014/equipment/" + reference.index())) {
                equipment.add(new DndCatalogEntry(reference.index(), reference.name()));
            }
        }
        return equipment;
    }

    private void validateReferences(List<DndCatalogEntry> references, String path) {
        if (references == null) {
            throw invalidResponse(path);
        }
        for (DndCatalogEntry reference : references) {
            if (reference == null || reference.index() == null || reference.name() == null) {
                throw invalidResponse(path);
            }
        }
    }

    private ExternalIntegrationException invalidResponse(String path) {
        logger.warn("D&D API returned an invalid response for {}", path);
        return new ExternalIntegrationException("D&D reference service returned an invalid response");
    }

    private <T> T get(String path, Class<T> responseType) {
        try {
            T response = restClient.get().uri(path).retrieve().body(responseType);
            if (response == null) {
                throw invalidResponse(path);
            }
            return response;
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() == 404) {
                throw new ResourceNotFoundException("D&D reference not found");
            }
            logger.warn("D&D API returned status {} for {}", exception.getStatusCode(), path);
            throw new ExternalIntegrationException("D&D reference service is unavailable", exception);
        } catch (RestClientException exception) {
            logger.warn("D&D API request failed for {}: {}", path, exception.toString());
            throw new ExternalIntegrationException("D&D reference service is unavailable", exception);
        }
    }

    public record CatalogResponse(List<DndCatalogEntry> results) {}
    public record CategoryResource(List<EquipmentReference> equipment) {}
    public record EquipmentReference(String index, String name, String url) {}
    public record RaceResource(String index, String name, String size, Integer speed,
            List<DndCatalogEntry> languages) {}
    public record ClassResource(String index, String name, @JsonProperty("hit_die") Integer hitDie,
            @JsonProperty("saving_throws") List<DndCatalogEntry> savingThrows) {}
    public record EquipmentResource(String index, String name,
            @JsonProperty("equipment_category") DndCatalogEntry equipmentCategory,
            @JsonProperty("armor_category") String armorCategory,
            List<DndCatalogEntry> properties,
            BigDecimal weight, List<String> desc, @JsonProperty("armor_class") ArmorClassResource armorClass,
            DamageResource damage) {}

    public record ArmorClassResource(Integer base, @JsonProperty("dex_bonus") boolean dexterityBonus,
            @JsonProperty("max_bonus") Integer maxBonus) {}
    public record DamageResource(@JsonProperty("damage_dice") String dice,
            @JsonProperty("damage_type") DndCatalogEntry type) {}
}
