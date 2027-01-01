package com.dpres.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "disaster_categories")
public class DisasterCategory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    private String nameTa;
    private String description;

    public DisasterCategory() {}
    public DisasterCategory(String name, String nameTa, String description) {
        this.name = name;
        this.nameTa = nameTa;
        this.description = description;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getNameTa() { return nameTa; }
    public void setNameTa(String nameTa) { this.nameTa = nameTa; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
