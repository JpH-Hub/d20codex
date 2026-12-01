package br.edu.ifsul.d20codex.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "equipment", uniqueConstraints = @UniqueConstraint(columnNames = "external_id"))
public class Equipment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "external_id", nullable = false)
    private String externalId;
    @Column(nullable = false)
    private String name;
    private String category;
    private String armorCategory;
    private Boolean twoHanded;

    protected Equipment() {}

    public Equipment(String externalId, String name, String category, String armorCategory, Boolean twoHanded) {
        this.externalId = externalId;
        this.name = name;
        this.category = category;
        updateRules(armorCategory, twoHanded);
    }

    public void updateRules(String armorCategory, Boolean twoHanded) {
        this.armorCategory = armorCategory;
        this.twoHanded = twoHanded;
    }

    public Long getId() { return id; }
    public String getExternalId() { return externalId; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getArmorCategory() { return armorCategory; }
    public Boolean getTwoHanded() { return twoHanded; }
}
