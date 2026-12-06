package com.farming.repository;

import com.farming.entity.PesticideAdvisory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PesticideAdvisoryRepository extends JpaRepository<PesticideAdvisory, Long> {
    List<PesticideAdvisory> findByCropIdAndPestId(Long cropId, Long pestId);
    List<PesticideAdvisory> findByCropId(Long cropId);
    List<PesticideAdvisory> findByPestId(Long pestId);
}
