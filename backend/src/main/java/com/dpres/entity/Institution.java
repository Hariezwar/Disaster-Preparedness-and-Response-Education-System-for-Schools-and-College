package com.dpres.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "institutions")
public class Institution {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 50)
    private String type;

    private String address;
    private String city;
    private String state;

    @Column(columnDefinition = "TEXT")
    private String assemblyPoints;

    @Column(columnDefinition = "TEXT")
    private String evacuationInstructions;

    @Column(columnDefinition = "TEXT")
    private String safetyTeamContacts;

    @Column(columnDefinition = "TEXT")
    private String accessibilityArrangements;

    private boolean active = true;
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getAssemblyPoints() { return assemblyPoints; }
    public void setAssemblyPoints(String assemblyPoints) { this.assemblyPoints = assemblyPoints; }
    public String getEvacuationInstructions() { return evacuationInstructions; }
    public void setEvacuationInstructions(String evacuationInstructions) { this.evacuationInstructions = evacuationInstructions; }
    public String getSafetyTeamContacts() { return safetyTeamContacts; }
    public void setSafetyTeamContacts(String safetyTeamContacts) { this.safetyTeamContacts = safetyTeamContacts; }
    public String getAccessibilityArrangements() { return accessibilityArrangements; }
    public void setAccessibilityArrangements(String accessibilityArrangements) { this.accessibilityArrangements = accessibilityArrangements; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
