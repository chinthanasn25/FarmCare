package com.farming.service;

import com.farming.entity.OrganicSolution;
import com.farming.entity.PlantScanRecord;
import com.farming.entity.UserAccount;

import java.util.List;

public interface PlantDoctorService {
    PlantScanRecord analyzeImage(byte[] imageBytes, String mimeType, UserAccount currentUser);
    PlantScanRecord saveToProfile(Long scanId, Long userId);
    List<PlantScanRecord> findHistoryForUser(Long userId);
    List<PlantScanRecord> findSavedForUser(Long userId);
    void deleteScan(Long scanId, Long userId);
    List<OrganicSolution> findRelevantOrganicSolutions(PlantScanRecord scan);
    boolean isAiConfigured();
}
