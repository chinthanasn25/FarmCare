package com.farming.repository;

import com.farming.entity.Crop;
import com.farming.entity.Pest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PestRepository extends JpaRepository<Pest, Long> {
    List<Pest> findByAffectedCrop(Crop crop);
    List<Pest> findByAffectedCropId(Long cropId);
    List<Pest> findByNameContainingIgnoreCaseOrSymptomsContainingIgnoreCase(String name, String symptoms);
}
