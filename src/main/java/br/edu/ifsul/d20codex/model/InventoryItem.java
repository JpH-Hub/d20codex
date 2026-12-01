package br.edu.ifsul.d20codex.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "inventory_items", uniqueConstraints = @UniqueConstraint(columnNames = {"character_id", "equipment_id"}))
public class InventoryItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "character_id", nullable = false)
    private Character character;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipment_id", nullable = false)
    private Equipment equipment;
    @Column(nullable = false)
    private int quantity;
    @Column(nullable = false)
    private boolean equipped;
    private Integer equippedQuantity;

    protected InventoryItem() {}

    public InventoryItem(Character character, Equipment equipment, int quantity) {
        this.character = character;
        this.equipment = equipment;
        this.quantity = quantity;
        this.equipped = false;
        this.equippedQuantity = 0;
    }

    public void addQuantity(int additionalQuantity) { this.quantity = Math.addExact(this.quantity, additionalQuantity); }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setEquippedQuantity(int equippedQuantity) {
        this.equippedQuantity = equippedQuantity;
        this.equipped = equippedQuantity > 0;
    }
    public Long getId() { return id; }
    public Character getCharacter() { return character; }
    public Equipment getEquipment() { return equipment; }
    public int getQuantity() { return quantity; }
    public int getEquippedQuantity() {
        // shortcut: legacy rows lack this column value; backfill if a migration tool is introduced.
        return equippedQuantity == null ? (equipped ? 1 : 0) : equippedQuantity;
    }
    public boolean isEquipped() { return getEquippedQuantity() > 0; }
}
