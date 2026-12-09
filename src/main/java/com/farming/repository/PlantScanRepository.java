package com.farming.repository;

import com.farming.entity.PlantScanRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlantScanRepository extends JpaRepository<PlantScanRecord, Long> {
    List<PlantScanRecord> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<PlantScanRecord> findByUserIdAndSavedToProfileTrueOrderByCreatedAtDesc(Long userId);
}
