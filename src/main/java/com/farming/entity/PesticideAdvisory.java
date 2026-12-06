package com.farming.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * Advisory guidance linking a crop and pest to safety instructions, label compliance,
 * protective gear, storage/disposal rules, and waiting period information.
 */
@Entity
@Table(name = "pesticide_advisories")
public class PesticideAdvisory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "crop_id", nullable = false)
    private Crop crop;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "pest_id", nullable = false)
    private Pest pest;

    @Column(nullable = false)
    private boolean verifiedRecord = false;

    @Column(nullable = false, length = 180)
    private String dataStatusLabel;

    @Column(nullable = false, length = 500)
    private String registeredProductInfo;

    @Column(nullable = false, length = 500)
    private String applicableCropAndPest;

    @Column(nullable = false, length = 1200)
    private String productLabelInstructions;

    @Column(nullable = false, length = 1200)
    private String safetyPrecautions;

    @Column(nullable = false, length = 800)
    private String protectiveEquipment;

    @Column(nullable = false, length = 800)
    private String storageDisposalGuidance;

    @Column(nullable = false, length = 500)
    private String waitingPeriodInfo;

    @Column(length = 800)
    private String organicAlternativeNote;

    private LocalDate updatedDate = LocalDate.now();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Crop getCrop() {
        return crop;
    }

    public void setCrop(Crop crop) {
        this.crop = crop;
    }

    public Pest getPest() {
        return pest;
    }

    public void setPest(Pest pest) {
        this.pest = pest;
    }

    public boolean isVerifiedRecord() {
        return verifiedRecord;
    }

    public void setVerifiedRecord(boolean verifiedRecord) {
        this.verifiedRecord = verifiedRecord;
    }

    public String getDataStatusLabel() {
        return dataStatusLabel;
    }

    public void setDataStatusLabel(String dataStatusLabel) {
        this.dataStatusLabel = dataStatusLabel;
    }

    public String getRegisteredProductInfo() {
        return registeredProductInfo;
    }

    public void setRegisteredProductInfo(String registeredProductInfo) {
        this.registeredProductInfo = registeredProductInfo;
    }

    public String getApplicableCropAndPest() {
        return applicableCropAndPest;
    }

    public void setApplicableCropAndPest(String applicableCropAndPest) {
        this.applicableCropAndPest = applicableCropAndPest;
    }

    public String getProductLabelInstructions() {
        return productLabelInstructions;
    }

    public void setProductLabelInstructions(String productLabelInstructions) {
        this.productLabelInstructions = productLabelInstructions;
    }

    public String getSafetyPrecautions() {
        return safetyPrecautions;
    }

    public void setSafetyPrecautions(String safetyPrecautions) {
        this.safetyPrecautions = safetyPrecautions;
    }

    public String getProtectiveEquipment() {
        return protectiveEquipment;
    }

    public void setProtectiveEquipment(String protectiveEquipment) {
        this.protectiveEquipment = protectiveEquipment;
    }

    public String getStorageDisposalGuidance() {
        return storageDisposalGuidance;
    }

    public void setStorageDisposalGuidance(String storageDisposalGuidance) {
        this.storageDisposalGuidance = storageDisposalGuidance;
    }

    public String getWaitingPeriodInfo() {
        return waitingPeriodInfo;
    }

    public void setWaitingPeriodInfo(String waitingPeriodInfo) {
        this.waitingPeriodInfo = waitingPeriodInfo;
    }

    public String getOrganicAlternativeNote() {
        return organicAlternativeNote;
    }

    public void setOrganicAlternativeNote(String organicAlternativeNote) {
        this.organicAlternativeNote = organicAlternativeNote;
    }

    public LocalDate getUpdatedDate() {
        return updatedDate;
    }

    public void setUpdatedDate(LocalDate updatedDate) {
        this.updatedDate = updatedDate;
    }
}
