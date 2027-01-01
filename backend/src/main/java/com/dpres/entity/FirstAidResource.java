package com.dpres.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "first_aid_resources")
public class FirstAidResource {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    private String titleTa;

    @Column(nullable = false, length = 80)
    private String category;

    private String summary;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String steps;

    @Column(columnDefinition = "TEXT")
    private String stepsTa;

    @Column(columnDefinition = "TEXT")
    private String doNotDo;

    @Column(nullable = false)
    private String disclaimer = "Educational only. Does not replace professional medical assistance.";

    private String iconClass;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getTitleTa() { return titleTa; }
    public void setTitleTa(String titleTa) { this.titleTa = titleTa; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public String getSteps() { return steps; }
    public void setSteps(String steps) { this.steps = steps; }
    public String getStepsTa() { return stepsTa; }
    public void setStepsTa(String stepsTa) { this.stepsTa = stepsTa; }
    public String getDoNotDo() { return doNotDo; }
    public void setDoNotDo(String doNotDo) { this.doNotDo = doNotDo; }
    public String getDisclaimer() { return disclaimer; }
    public void setDisclaimer(String disclaimer) { this.disclaimer = disclaimer; }
    public String getIconClass() { return iconClass; }
    public void setIconClass(String iconClass) { this.iconClass = iconClass; }
}
