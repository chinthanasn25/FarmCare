package com.farming.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

/**
 * Agricultural crop entity with cultivation and environmental details.
 */
@Entity
@Table(name = "crops")
public class Crop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @NotBlank
    @Column(nullable = false, length = 60)
    private String category;

    @Column(nullable = false, length = 1000)
    private String description;

    @Column(length = 120)
    private String growingSeason;

    @Column(length = 200)
    private String soilType;

    @Column(length = 200)
    private String climateInfo;

    @Column(length = 200)
    private String waterRequirement;

    @Column(length = 1500)
    private String growingGuide;

    @Column(length = 500)
    private String imageUrl;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getGrowingSeason() {
        return growingSeason;
    }

    public void setGrowingSeason(String growingSeason) {
        this.growingSeason = growingSeason;
    }

    public String getSoilType() {
        return soilType;
    }

    public void setSoilType(String soilType) {
        this.soilType = soilType;
    }

    public String getClimateInfo() {
        return climateInfo;
    }

    public void setClimateInfo(String climateInfo) {
        this.climateInfo = climateInfo;
    }

    public String getWaterRequirement() {
        return waterRequirement;
    }

    public void setWaterRequirement(String waterRequirement) {
        this.waterRequirement = waterRequirement;
    }

    public String getGrowingGuide() {
        return growingGuide;
    }

    public void setGrowingGuide(String growingGuide) {
        this.growingGuide = growingGuide;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}
