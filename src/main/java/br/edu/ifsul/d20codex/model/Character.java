package br.edu.ifsul.d20codex.model;

import java.time.Instant;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "characters")
public class Character {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String race;
    private String characterClass;
    private int level;
    private int strength;
    private int dexterity;
    private int constitution;
    private int intelligence;
    private int wisdom;
    private int charisma;
    private Instant createdAt;

    protected Character() {}

    public Character(String name, String race, String characterClass, int level, int strength,
                     int dexterity, int constitution, int intelligence, int wisdom, int charisma) {
        update(name, race, characterClass, level, strength, dexterity, constitution, intelligence, wisdom, charisma);
        this.createdAt = Instant.now();
    }

    public void update(String name, String race, String characterClass, int level, int strength,
                       int dexterity, int constitution, int intelligence, int wisdom, int charisma) {
        this.name = name;
        this.race = race;
        this.characterClass = characterClass;
        this.level = level;
        this.strength = strength;
        this.dexterity = dexterity;
        this.constitution = constitution;
        this.intelligence = intelligence;
        this.wisdom = wisdom;
        this.charisma = charisma;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getRace() { return race; }
    public String getCharacterClass() { return characterClass; }
    public int getLevel() { return level; }
    public int getStrength() { return strength; }
    public int getDexterity() { return dexterity; }
    public int getConstitution() { return constitution; }
    public int getIntelligence() { return intelligence; }
    public int getWisdom() { return wisdom; }
    public int getCharisma() { return charisma; }
    public Instant getCreatedAt() { return createdAt; }
}
