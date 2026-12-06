package com.farming.service;

import com.farming.entity.PesticideAdvisory;

import java.util.List;
import java.util.Optional;

public interface AdvisoryService {
    List<PesticideAdvisory> findAll();
    List<PesticideAdvisory> search(Long cropId, Long pestId);
    Optional<PesticideAdvisory> findById(Long id);
    PesticideAdvisory save(PesticideAdvisory advisory);
    void deleteById(Long id);
    long count();
}
