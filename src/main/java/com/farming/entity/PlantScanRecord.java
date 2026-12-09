package com.farming.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Stores AI Plant Doctor crop/leaf image analysis results and scan history for a farmer.
 */
@Entity
@Table(name = "plant_scans")
public class PlantScanRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private UserAccount user;

    @Lob
    @Column(columnDefinition = "LONGBLOB")
    private byte[] imageBytes;

    @Column(length = 60)
    private String mimeType;

    @Column(nullable = false)
    private boolean imageClear = true;

    @Column(length = 120)
    private String detectedCrop;

    @Column(length = 180)
    private String suspectedCondition;

    @Column(length = 60)
    private String healthStatus;

    private Integer confidencePercent;

    @Column(length = 1200)
    private String symptomsDetected;

    @Column(length = 1200)
    private String possibleCauses;

    @Column(length = 600)
    private String severityAssessment;

    @Column(length = 1500)
    private String preventiveMeasures;

    @Column(length = 1500)
    private String organicTreatmentOptions;

    @Column(length = 1200)
    private String soilAndCropSuggestions;

    @Column(length = 1200)
    private String chemicalSafetyNote;

    @Column(length = 1200)
    private String trustedReferenceLinks;

    @Column(length = 120)
    private String matchedOrganicCategory;

    @Column(nullable = false)
    private boolean savedToProfile = false;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UserAccount getUser() {
        return user;
    }

    public void setUser(UserAccount user) {
        this.user = user;
    }

    public byte[] getImageBytes() {
        return imageBytes;
    }

    public void setImageBytes(byte[] imageBytes) {
        this.imageBytes = imageBytes;
    }

    public String getMimeType() {
        return mimeType;
    }

    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }

    public boolean isImageClear() {
        return imageClear;
    }

    public void setImageClear(boolean imageClear) {
        this.imageClear = imageClear;
    }

    public String getDetectedCrop() {
        return detectedCrop;
    }

    public void setDetectedCrop(String detectedCrop) {
        this.detectedCrop = detectedCrop;
    }

    public String getSuspectedCondition() {
        return suspectedCondition;
    }

    public void setSuspectedCondition(String suspectedCondition) {
        this.suspectedCondition = suspectedCondition;
    }

    public String getHealthStatus() {
        return healthStatus;
    }

    public void setHealthStatus(String healthStatus) {
        this.healthStatus = healthStatus;
    }

    public Integer getConfidencePercent() {
        return confidencePercent;
    }

    public void setConfidencePercent(Integer confidencePercent) {
        this.confidencePercent = confidencePercent;
    }

    public String getSymptomsDetected() {
        return symptomsDetected;
    }

    public void setSymptomsDetected(String symptomsDetected) {
        this.symptomsDetected = symptomsDetected;
    }

    public String getPossibleCauses() {
        return possibleCauses;
    }

    public void setPossibleCauses(String possibleCauses) {
        this.possibleCauses = possibleCauses;
    }

    public String getSeverityAssessment() {
        return severityAssessment;
    }

    public void setSeverityAssessment(String severityAssessment) {
        this.severityAssessment = severityAssessment;
    }

    public String getPreventiveMeasures() {
        return preventiveMeasures;
    }

    public void setPreventiveMeasures(String preventiveMeasures) {
        this.preventiveMeasures = preventiveMeasures;
    }

    public String getOrganicTreatmentOptions() {
        return organicTreatmentOptions;
    }

    public void setOrganicTreatmentOptions(String organicTreatmentOptions) {
        this.organicTreatmentOptions = organicTreatmentOptions;
    }

    public String getSoilAndCropSuggestions() {
        return soilAndCropSuggestions;
    }

    public void setSoilAndCropSuggestions(String soilAndCropSuggestions) {
        this.soilAndCropSuggestions = soilAndCropSuggestions;
    }

    public String getChemicalSafetyNote() {
        return chemicalSafetyNote;
    }

    public void setChemicalSafetyNote(String chemicalSafetyNote) {
        this.chemicalSafetyNote = chemicalSafetyNote;
    }

    public String getTrustedReferenceLinks() {
        return trustedReferenceLinks;
    }

    public void setTrustedReferenceLinks(String trustedReferenceLinks) {
        this.trustedReferenceLinks = trustedReferenceLinks;
    }

    public String getMatchedOrganicCategory() {
        return matchedOrganicCategory;
    }

    public void setMatchedOrganicCategory(String matchedOrganicCategory) {
        this.matchedOrganicCategory = matchedOrganicCategory;
    }

    public boolean isSavedToProfile() {
        return savedToProfile;
    }

    public void setSavedToProfile(boolean savedToProfile) {
        this.savedToProfile = savedToProfile;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
