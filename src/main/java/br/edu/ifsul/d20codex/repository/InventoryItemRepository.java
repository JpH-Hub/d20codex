package br.edu.ifsul.d20codex.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import br.edu.ifsul.d20codex.model.InventoryItem;

public interface InventoryItemRepository extends JpaRepository<InventoryItem, Long> {
    List<InventoryItem> findByCharacterId(Long characterId);
    Optional<InventoryItem> findByCharacterIdAndEquipmentId(Long characterId, Long equipmentId);
    Optional<InventoryItem> findByIdAndCharacterId(Long id, Long characterId);
    void deleteByCharacterId(Long characterId);
}
