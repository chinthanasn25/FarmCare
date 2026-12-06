package com.farming.service;

import com.farming.entity.Pest;

import java.util.List;
import java.util.Optional;

public interface PestService {
    List<Pest> findAll();
    List<Pest> findByCropId(Long cropId);
    List<Pest> search(String keyword, Long cropId);
    Optional<Pest> findById(Long id);
    Pest save(Pest pest);
    void deleteById(Long id);
    long count();
}
