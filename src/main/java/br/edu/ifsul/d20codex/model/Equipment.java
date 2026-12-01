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

    protected Equipment() {}

    public Equipment(String externalId, String name, String category) {
        this.externalId = externalId;
        this.name = name;
        this.category = category;
    }

    public Long getId() { return id; }
    public String getExternalId() { return externalId; }
    public String getName() { return name; }
    public String getCategory() { return category; }
}
