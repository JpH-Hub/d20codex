package br.edu.ifsul.d20codex.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.ifsul.d20codex.model.Character;

public interface CharacterRepository extends JpaRepository<Character, Long> {}
