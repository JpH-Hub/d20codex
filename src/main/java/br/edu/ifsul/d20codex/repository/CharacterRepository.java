package br.edu.ifsul.d20codex.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.Optional;

import br.edu.ifsul.d20codex.model.Character;

public interface CharacterRepository extends JpaRepository<Character, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select character from Character character where character.id = :id")
    Optional<Character> findByIdForUpdate(@Param("id") Long id);
}
