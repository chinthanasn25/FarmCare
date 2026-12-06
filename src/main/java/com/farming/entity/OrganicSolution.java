package com.farming.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

/**
 * Organic and biological farming solution for sustainable pest and soil management.
 */
@Entity
@Table(name = "organic_solutions")
public class OrganicSolution {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, length = 140)
    private String title;

    @NotBlank
    @Column(nullable = false, length = 80)
    private String category;

    @Column(nullable = false, length = 600)
    private String summary;

    @Column(nullable = false, length = 1800)
    private String implementationSteps;

    @Column(length = 600)
    private String benefits;

    @Column(length = 500)
    private String imageUrl;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getImplementationSteps() {
        return implementationSteps;
    }

    public void setImplementationSteps(String implementationSteps) {
        this.implementationSteps = implementationSteps;
    }

    public String getBenefits() {
        return benefits;
    }

    public void setBenefits(String benefits) {
        this.benefits = benefits;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}
