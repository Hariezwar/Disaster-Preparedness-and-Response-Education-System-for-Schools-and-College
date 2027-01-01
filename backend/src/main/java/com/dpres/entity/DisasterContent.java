package com.dpres.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "disaster_contents")
public class DisasterContent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id", nullable = false)
    private DisasterCategory category;

    @Column(nullable = false, length = 150)
    private String title;

    private String titleTa;

    @Column(nullable = false, unique = true, length = 100)
    private String slug;

    @Column(columnDefinition = "TEXT")
    private String summary;

    @Column(columnDefinition = "TEXT")
    private String summaryTa;

    @Column(columnDefinition = "TEXT")
    private String causes;

    @Column(columnDefinition = "TEXT")
    private String warningSigns;

    @Column(columnDefinition = "TEXT")
    private String possibleEffects;

    @Column(columnDefinition = "TEXT")
    private String preventiveMeasures;

    @Column(columnDefinition = "TEXT")
    private String beforePrecautions;

    @Column(columnDefinition = "TEXT")
    private String duringInstructions;

    @Column(columnDefinition = "TEXT")
    private String afterPrecautions;

    @Column(columnDefinition = "TEXT")
    private String safetyTips;

    private String imageUrl;
    private String videoUrl;
    private String reviewedBy;
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public DisasterCategory getCategory() { return category; }
    public void setCategory(DisasterCategory category) { this.category = category; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getTitleTa() { return titleTa; }
    public void setTitleTa(String titleTa) { this.titleTa = titleTa; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public String getSummaryTa() { return summaryTa; }
    public void setSummaryTa(String summaryTa) { this.summaryTa = summaryTa; }
    public String getCauses() { return causes; }
    public void setCauses(String causes) { this.causes = causes; }
    public String getWarningSigns() { return warningSigns; }
    public void setWarningSigns(String warningSigns) { this.warningSigns = warningSigns; }
    public String getPossibleEffects() { return possibleEffects; }
    public void setPossibleEffects(String possibleEffects) { this.possibleEffects = possibleEffects; }
    public String getPreventiveMeasures() { return preventiveMeasures; }
    public void setPreventiveMeasures(String preventiveMeasures) { this.preventiveMeasures = preventiveMeasures; }
    public String getBeforePrecautions() { return beforePrecautions; }
    public void setBeforePrecautions(String beforePrecautions) { this.beforePrecautions = beforePrecautions; }
    public String getDuringInstructions() { return duringInstructions; }
    public void setDuringInstructions(String duringInstructions) { this.duringInstructions = duringInstructions; }
    public String getAfterPrecautions() { return afterPrecautions; }
    public void setAfterPrecautions(String afterPrecautions) { this.afterPrecautions = afterPrecautions; }
    public String getSafetyTips() { return safetyTips; }
    public void setSafetyTips(String safetyTips) { this.safetyTips = safetyTips; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getVideoUrl() { return videoUrl; }
    public void setVideoUrl(String videoUrl) { this.videoUrl = videoUrl; }
    public String getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(String reviewedBy) { this.reviewedBy = reviewedBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
